package com.polling.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/**
 * Per-poll item in a user's voting status summary.
 */
public class UserVotingStatusItem {

    private String pollId;
    private String question;
    private String description;

    @JsonProperty("isActive")
    private boolean isActive;

    private List<String> options;
    private boolean hasVoted;
    private String selectedOption;
    private Instant votedAt;
    private Instant pollCreatedAt;

    public UserVotingStatusItem() {
    }

    public String getPollId() {
        return pollId;
    }

    public void setPollId(String pollId) {
        this.pollId = pollId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @JsonProperty("isActive")
    public boolean isActive() {
        return isActive;
    }

    @JsonProperty("isActive")
    public void setActive(boolean active) {
        isActive = active;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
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

    public Instant getPollCreatedAt() {
        return pollCreatedAt;
    }

    public void setPollCreatedAt(Instant pollCreatedAt) {
        this.pollCreatedAt = pollCreatedAt;
    }
}
