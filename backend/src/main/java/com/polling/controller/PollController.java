package com.polling.controller;

import com.polling.dto.request.PollRequest;
import com.polling.dto.request.PollStatusRequest;
import com.polling.dto.response.PollResponse;
import com.polling.security.CustomUserDetails;
import com.polling.service.PollService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for listing, creating, updating, toggling, and deleting polls.
 */
@RestController
@RequestMapping("/api/polls")
public class PollController {

    private final PollService pollService;

    public PollController(PollService pollService) {
        this.pollService = pollService;
    }

    @GetMapping("/active")
    public ResponseEntity<List<PollResponse>> getActivePolls(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(pollService.getActivePolls(principal));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PollResponse>> getAllPolls() {
        return ResponseEntity.ok(pollService.getAllPollsForAdmin());
    }

    @GetMapping("/{pollId}")
    public ResponseEntity<PollResponse> getPollById(
            @PathVariable String pollId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(pollService.getPollById(pollId, principal));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PollResponse> createPoll(
            @Valid @RequestBody PollRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pollService.createPoll(request, principal));
    }

    @PutMapping("/{pollId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PollResponse> updatePoll(
            @PathVariable String pollId,
            @Valid @RequestBody PollRequest request
    ) {
        return ResponseEntity.ok(pollService.updatePoll(pollId, request));
    }

    @PatchMapping("/{pollId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PollResponse> updatePollStatus(
            @PathVariable String pollId,
            @Valid @RequestBody PollStatusRequest request
    ) {
        return ResponseEntity.ok(pollService.updatePollStatus(pollId, request.getIsActive()));
    }

    @DeleteMapping("/{pollId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deletePoll(@PathVariable String pollId) {
        pollService.deletePoll(pollId);
        return ResponseEntity.ok(Map.of("message", "Poll deleted successfully"));
    }
}
