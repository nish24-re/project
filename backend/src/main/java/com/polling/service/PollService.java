package com.polling.service;

import com.polling.dto.request.PollRequest;
import com.polling.dto.response.AdminStatsResponse;
import com.polling.dto.response.PollResponse;
import com.polling.exception.ConflictException;
import com.polling.exception.ForbiddenOperationException;
import com.polling.exception.ResourceNotFoundException;
import com.polling.model.Poll;
import com.polling.model.Role;
import com.polling.model.Vote;
import com.polling.repository.PollRepository;
import com.polling.repository.UserRepository;
import com.polling.repository.VoteRepository;
import com.polling.security.CustomUserDetails;
import com.polling.util.ValidationUtils;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Business operations for poll lifecycle management and dynamic participation summaries.
 */
@Service
public class PollService {

    private final PollRepository pollRepository;
    private final VoteRepository voteRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public PollService(
            PollRepository pollRepository,
            VoteRepository voteRepository,
            UserRepository userRepository,
            MongoTemplate mongoTemplate
    ) {
        this.pollRepository = pollRepository;
        this.voteRepository = voteRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<PollResponse> getActivePolls(CustomUserDetails currentUser) {
        List<Poll> activePolls = pollRepository.findByIsActiveTrueOrderByCreatedAtDesc();
        Map<String, Vote> userVotesByPollId = voteRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .collect(Collectors.toMap(Vote::getPollId, vote -> vote, (a, b) -> a));

        List<String> pollIds = activePolls.stream().map(Poll::getId).toList();
        Map<String, Long> voteCounts = countVotesByPollIds(pollIds);

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        return activePolls.stream().map(poll -> {
            Vote vote = userVotesByPollId.get(poll.getId());
            boolean hasVoted = vote != null;
            Long totalVotes = (isAdmin || hasVoted) ? voteCounts.getOrDefault(poll.getId(), 0L) : null;
            return toPollResponse(poll, vote, totalVotes);
        }).toList();
    }

    public List<PollResponse> getAllPollsForAdmin() {
        List<Poll> polls = pollRepository.findAllByOrderByCreatedAtDesc();
        List<String> pollIds = polls.stream().map(Poll::getId).toList();
        Map<String, Long> voteCounts = countVotesByPollIds(pollIds);

        return polls.stream()
                .map(poll -> toPollResponse(poll, null, voteCounts.getOrDefault(poll.getId(), 0L)))
                .toList();
    }

    public PollResponse getPollById(String pollId, CustomUserDetails currentUser) {
        Poll poll = findPollOrThrow(pollId);

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isAdmin && !poll.isActive()) {
            throw new ForbiddenOperationException("This poll is currently inactive and unavailable");
        }

        Vote vote = voteRepository.findByUserIdAndPollId(currentUser.getId(), pollId).orElse(null);
        boolean hasVoted = vote != null;
        Long totalVotes = (isAdmin || hasVoted) ? voteRepository.countByPollId(pollId) : null;

        return toPollResponse(poll, vote, totalVotes);
    }

    public PollResponse createPoll(PollRequest request, CustomUserDetails admin) {
        String question = ValidationUtils.normalizeText(request.getQuestion());
        String description = ValidationUtils.normalizeText(request.getDescription());
        List<String> options = ValidationUtils.sanitizePollOptions(request.getOptions());
        boolean isActive = request.getIsActive() == null || request.getIsActive();
        Instant now = Instant.now();

        Poll poll = new Poll(
                question,
                description.isEmpty() ? null : description,
                options,
                admin.getId(),
                admin.getUsername(),
                isActive,
                now,
                now
        );

        Poll saved = pollRepository.save(poll);
        return toPollResponse(saved, null, 0L);
    }

    public PollResponse updatePoll(String pollId, PollRequest request) {
        Poll existing = findPollOrThrow(pollId);

        String question = ValidationUtils.normalizeText(request.getQuestion());
        String description = ValidationUtils.normalizeText(request.getDescription());
        List<String> newOptions = ValidationUtils.sanitizePollOptions(request.getOptions());

        List<Vote> existingVotes = voteRepository.findByPollId(pollId);
        if (!existingVotes.isEmpty()) {
            Set<String> newOptionSet = Set.copyOf(newOptions);
            for (Vote vote : existingVotes) {
                if (!newOptionSet.contains(vote.getSelectedOption())) {
                    throw new ConflictException(
                            "Cannot remove option '" + vote.getSelectedOption() + "' because votes have already been cast for it"
                    );
                }
            }
        }

        existing.setQuestion(question);
        existing.setDescription(description.isEmpty() ? null : description);
        existing.setOptions(newOptions);
        if (request.getIsActive() != null) {
            existing.setActive(request.getIsActive());
        }
        existing.setUpdatedAt(Instant.now());

        Poll updated = pollRepository.save(existing);
        return toPollResponse(updated, null, (long) existingVotes.size());
    }

    public PollResponse updatePollStatus(String pollId, boolean isActive) {
        Poll poll = findPollOrThrow(pollId);
        poll.setActive(isActive);
        poll.setUpdatedAt(Instant.now());
        Poll updated = pollRepository.save(poll);
        long totalVotes = voteRepository.countByPollId(pollId);
        return toPollResponse(updated, null, totalVotes);
    }

    public void deletePoll(String pollId) {
        Poll poll = findPollOrThrow(pollId);
        voteRepository.deleteByPollId(pollId);
        pollRepository.delete(poll);
    }

    public AdminStatsResponse getAdminStats() {
        List<Poll> polls = pollRepository.findAllByOrderByCreatedAtDesc();
        long totalPolls = polls.size();
        long activePolls = polls.stream().filter(Poll::isActive).count();
        long inactivePolls = totalPolls - activePolls;
        long totalUsers = userRepository.countByRole(Role.USER);
        long totalVotes = voteRepository.count();

        List<String> pollIds = polls.stream().map(Poll::getId).toList();
        Map<String, Long> voteCounts = countVotesByPollIds(pollIds);

        double averageVotesPerPoll = totalPolls == 0
                ? 0.0
                : ValidationUtils.roundOneDecimal((double) totalVotes / totalPolls);

        List<AdminStatsResponse.PollParticipationSummary> participation = polls.stream()
                .map(poll -> {
                    long votes = voteCounts.getOrDefault(poll.getId(), 0L);
                    double pct = totalUsers == 0
                            ? 0.0
                            : ValidationUtils.roundOneDecimal((votes * 100.0) / totalUsers);
                    return new AdminStatsResponse.PollParticipationSummary(
                            poll.getId(),
                            poll.getQuestion(),
                            poll.isActive(),
                            votes,
                            pct
                    );
                })
                .toList();

        AdminStatsResponse response = new AdminStatsResponse();
        response.setTotalPolls(totalPolls);
        response.setActivePolls(activePolls);
        response.setInactivePolls(inactivePolls);
        response.setTotalUsers(totalUsers);
        response.setTotalVotes(totalVotes);
        response.setAverageVotesPerPoll(averageVotesPerPoll);
        response.setPollParticipation(participation);
        return response;
    }

    public Poll findPollOrThrow(String pollId) {
        return pollRepository.findById(pollId)
                .orElseThrow(() -> new ResourceNotFoundException("Poll not found with id: " + pollId));
    }

    private Map<String, Long> countVotesByPollIds(Collection<String> pollIds) {
        Map<String, Long> counts = new HashMap<>();
        if (pollIds == null || pollIds.isEmpty()) {
            return counts;
        }

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("pollId").in(pollIds)),
                Aggregation.group("pollId").count().as("count")
        );

        AggregationResults<Document> results = mongoTemplate.aggregate(aggregation, Vote.class, Document.class);
        for (Document doc : results.getMappedResults()) {
            String id = doc.getString("_id");
            Number count = doc.get("count", Number.class);
            if (id != null && count != null) {
                counts.put(id, count.longValue());
            }
        }
        return counts;
    }

    private PollResponse toPollResponse(Poll poll, Vote currentUserVote, Long totalVotes) {
        PollResponse response = new PollResponse();
        response.setId(poll.getId());
        response.setQuestion(poll.getQuestion());
        response.setDescription(poll.getDescription());
        response.setOptions(poll.getOptions());
        response.setCreatedBy(poll.getCreatedBy());
        response.setCreatedByUsername(poll.getCreatedByUsername());
        response.setActive(poll.isActive());
        response.setCreatedAt(poll.getCreatedAt());
        response.setUpdatedAt(poll.getUpdatedAt());
        response.setTotalVotes(totalVotes);
        if (currentUserVote != null) {
            response.setHasVoted(true);
            response.setSelectedOption(currentUserVote.getSelectedOption());
            response.setVotedAt(currentUserVote.getCreatedAt());
        } else {
            response.setHasVoted(false);
        }
        return response;
    }
}
