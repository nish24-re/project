package com.polling.controller;

import com.polling.dto.request.VoteRequest;
import com.polling.dto.response.MyVoteResponse;
import com.polling.dto.response.PollResultsResponse;
import com.polling.dto.response.UserVotingStatusResponse;
import com.polling.security.CustomUserDetails;
import com.polling.service.VoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for casting votes, checking personal voting status, and viewing dynamic poll results.
 */
@RestController
@RequestMapping("/api")
public class VoteController {

    private final VoteService voteService;

    public VoteController(VoteService voteService) {
        this.voteService = voteService;
    }

    @PostMapping("/polls/{pollId}/vote")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PollResultsResponse> castVote(
            @PathVariable String pollId,
            @Valid @RequestBody VoteRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(voteService.castVote(pollId, request, principal));
    }

    @GetMapping("/polls/{pollId}/results")
    public ResponseEntity<PollResultsResponse> getPollResults(
            @PathVariable String pollId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(voteService.getPollResults(pollId, principal));
    }

    @GetMapping("/polls/{pollId}/my-vote")
    public ResponseEntity<MyVoteResponse> getMyVoteForPoll(
            @PathVariable String pollId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(voteService.getMyVoteForPoll(pollId, principal));
    }

    @GetMapping("/votes/my-status")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserVotingStatusResponse> getMyVotingStatus(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(voteService.getMyVotingStatus(principal));
    }
}
