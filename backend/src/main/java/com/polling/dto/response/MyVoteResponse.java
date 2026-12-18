package com.polling.dto.response;

import java.time.Instant;

/**
 * Current user's voting status for an individual poll.
 */
public class MyVoteResponse {

    private String pollId;
    private boolean hasVoted;
    private String selectedOption;
    private Instant votedAt;

    public MyVoteResponse() {
    }

    public MyVoteResponse(String pollId, boolean hasVoted, String selectedOption, Instant votedAt) {
        this.pollId = pollId;
        this.hasVoted = hasVoted;
        this.selectedOption = selectedOption;
        this.votedAt = votedAt;
    }

    public String getPollId() {
        return pollId;
    }

    public void setPollId(String pollId) {
        this.pollId = pollId;
    }

    public boolean isHasVoted() {
        return hasVoted;
    }

    public void setHasVoted(boolean hasVoted) {
        this.hasVoted = hasVoted;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public Instant getVotedAt() {
        return votedAt;
    }

    public void setVotedAt(Instant votedAt) {
        this.votedAt = votedAt;
    }
}
