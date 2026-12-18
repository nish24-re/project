package com.polling.service;

import com.polling.dto.request.VoteRequest;
import com.polling.dto.response.MyVoteResponse;
import com.polling.dto.response.OptionResultResponse;
import com.polling.dto.response.PollResultsResponse;
import com.polling.dto.response.UserVotingStatusItem;
import com.polling.dto.response.UserVotingStatusResponse;
import com.polling.exception.BadRequestException;
import com.polling.exception.DuplicateVoteException;
import com.polling.exception.ForbiddenOperationException;
import com.polling.model.Poll;
import com.polling.model.Role;
import com.polling.model.Vote;
import com.polling.repository.PollRepository;
import com.polling.repository.UserRepository;
import com.polling.repository.VoteRepository;
import com.polling.security.CustomUserDetails;
import com.polling.util.ValidationUtils;
import org.bson.Document;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Enforces the single-vote-per-user-per-poll rule and dynamically computes poll results from MongoDB.
 */
@Service
public class VoteService {

    private final PollService pollService;
    private final PollRepository pollRepository;
    private final VoteRepository voteRepository;
    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public VoteService(
            PollService pollService,
            PollRepository pollRepository,
            VoteRepository voteRepository,
            UserRepository userRepository,
            MongoTemplate mongoTemplate
    ) {
        this.pollService = pollService;
        this.pollRepository = pollRepository;
        this.voteRepository = voteRepository;
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public PollResultsResponse castVote(String pollId, VoteRequest request, CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getRole() != Role.USER) {
            throw new ForbiddenOperationException("Only users with USER role can cast votes");
        }

        Poll poll = pollService.findPollOrThrow(pollId);

        if (!poll.isActive()) {
            throw new BadRequestException("This poll is currently inactive and not accepting votes");
        }

        String selectedOption = ValidationUtils.normalizeText(request.getSelectedOption());
        if (!poll.getOptions().contains(selectedOption)) {
            throw new BadRequestException("Selected option is not valid for this poll");
        }

        if (voteRepository.existsByUserIdAndPollId(currentUser.getId(), pollId)) {
            throw new DuplicateVoteException("You have already voted in this poll");
        }

        Vote vote = new Vote(currentUser.getId(), pollId, selectedOption, Instant.now());
        try {
            voteRepository.save(vote);
        } catch (DuplicateKeyException ex) {
            // Guarantees single-vote integrity under concurrent/simultaneous voting requests.
            throw new DuplicateVoteException("You have already voted in this poll");
        }

        return computePollResults(poll, true, selectedOption);
    }

    public PollResultsResponse getPollResults(String pollId, CustomUserDetails currentUser) {
        Poll poll = pollService.findPollOrThrow(pollId);
        Optional<Vote> myVote = voteRepository.findByUserIdAndPollId(currentUser.getId(), pollId);

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        if (!isAdmin) {
            if (!poll.isActive()) {
                throw new ForbiddenOperationException("Results for inactive polls are restricted to administrators");
            }
            if (myVote.isEmpty()) {
                throw new ForbiddenOperationException("You must vote in this poll before viewing its results");
            }
        }

        return computePollResults(
                poll,
                myVote.isPresent(),
                myVote.map(Vote::getSelectedOption).orElse(null)
        );
    }

    public MyVoteResponse getMyVoteForPoll(String pollId, CustomUserDetails currentUser) {
        Poll poll = pollService.findPollOrThrow(pollId);
        if (currentUser.getRole() != Role.ADMIN && !poll.isActive()) {
            throw new ForbiddenOperationException("This poll is currently inactive and unavailable");
        }

        Optional<Vote> vote = voteRepository.findByUserIdAndPollId(currentUser.getId(), pollId);
        return new MyVoteResponse(
                pollId,
                vote.isPresent(),
                vote.map(Vote::getSelectedOption).orElse(null),
                vote.map(Vote::getCreatedAt).orElse(null)
        );
    }

    public UserVotingStatusResponse getMyVotingStatus(CustomUserDetails currentUser) {
        List<Poll> activePolls = pollRepository.findByIsActiveTrueOrderByCreatedAtDesc();
        List<Vote> allMyVotes = voteRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());

        Map<String, Vote> votesByPollId = allMyVotes.stream()
                .collect(Collectors.toMap(Vote::getPollId, v -> v, (a, b) -> a));

        List<UserVotingStatusItem> items = activePolls.stream().map(poll -> {
            Vote vote = votesByPollId.get(poll.getId());
            UserVotingStatusItem item = new UserVotingStatusItem();
            item.setPollId(poll.getId());
            item.setQuestion(poll.getQuestion());
            item.setDescription(poll.getDescription());
            item.setActive(poll.isActive());
            item.setOptions(poll.getOptions());
            item.setPollCreatedAt(poll.getCreatedAt());
            if (vote != null) {
                item.setHasVoted(true);
                item.setSelectedOption(vote.getSelectedOption());
                item.setVotedAt(vote.getCreatedAt());
            } else {
                item.setHasVoted(false);
            }
            return item;
        }).toList();

        long activePollsCount = activePolls.size();
        long votedActivePollsCount = items.stream().filter(UserVotingStatusItem::isHasVoted).count();
        long pendingActivePollsCount = activePollsCount - votedActivePollsCount;

        UserVotingStatusResponse response = new UserVotingStatusResponse();
        response.setActivePollsCount(activePollsCount);
        response.setVotedActivePollsCount(votedActivePollsCount);
        response.setPendingActivePollsCount(pendingActivePollsCount);
        response.setTotalVotesCast(allMyVotes.size());
        response.setItems(items);
        return response;
    }

    private PollResultsResponse computePollResults(Poll poll, boolean userHasVoted, String userSelectedOption) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("pollId").is(poll.getId())),
                Aggregation.group("selectedOption").count().as("count")
        );

        AggregationResults<Document> aggregated = mongoTemplate.aggregate(aggregation, Vote.class, Document.class);
        Map<String, Long> optionCounts = new HashMap<>();
        long totalVotes = 0L;

        for (Document doc : aggregated.getMappedResults()) {
            String option = doc.getString("_id");
            Number count = doc.get("count", Number.class);
            if (option != null && count != null) {
                long value = count.longValue();
                optionCounts.put(option, value);
                totalVotes += value;
            }
        }

        final long finalTotalVotes = totalVotes;
        List<OptionResultResponse> optionResults = poll.getOptions().stream()
                .map(option -> {
                    long count = optionCounts.getOrDefault(option, 0L);
                    double percentage = finalTotalVotes == 0
                            ? 0.0
                            : ValidationUtils.roundOneDecimal((count * 100.0) / finalTotalVotes);
                    return new OptionResultResponse(option, count, percentage);
                })
                .toList();

        long totalEligibleUsers = userRepository.countByRole(Role.USER);
        double participationPercentage = totalEligibleUsers == 0
                ? 0.0
                : ValidationUtils.roundOneDecimal((finalTotalVotes * 100.0) / totalEligibleUsers);

        PollResultsResponse response = new PollResultsResponse();
        response.setPollId(poll.getId());
        response.setQuestion(poll.getQuestion());
        response.setDescription(poll.getDescription());
        response.setActive(poll.isActive());
        response.setTotalVotes(finalTotalVotes);
        response.setTotalEligibleUsers(totalEligibleUsers);
        response.setParticipationPercentage(participationPercentage);
        response.setResults(optionResults);
        response.setUserHasVoted(userHasVoted);
        response.setUserSelectedOption(userSelectedOption);
        response.setCreatedAt(poll.getCreatedAt());
        response.setUpdatedAt(poll.getUpdatedAt());
        return response;
    }
}
