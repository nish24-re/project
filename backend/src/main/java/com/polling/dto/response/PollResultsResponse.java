package com.polling.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/**
 * Dynamically computed results and participation statistics for a poll.
 */
public class PollResultsResponse {

    private String pollId;
    private String question;
    private String description;

    @JsonProperty("isActive")
    private boolean isActive;

    private long totalVotes;
    private long totalEligibleUsers;
    private double participationPercentage;
    private List<OptionResultResponse> results;
    private boolean userHasVoted;
    private String userSelectedOption;
    private Instant createdAt;
    private Instant updatedAt;

    public PollResultsResponse() {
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

    public long getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(long totalVotes) {
        this.totalVotes = totalVotes;
    }

    public long getTotalEligibleUsers() {
        return totalEligibleUsers;
    }

    public void setTotalEligibleUsers(long totalEligibleUsers) {
        this.totalEligibleUsers = totalEligibleUsers;
    }

    public double getParticipationPercentage() {
        return participationPercentage;
    }

    public void setParticipationPercentage(double participationPercentage) {
        this.participationPercentage = participationPercentage;
    }

    public List<OptionResultResponse> getResults() {
        return results;
    }

    public void setResults(List<OptionResultResponse> results) {
        this.results = results;
    }

    public boolean isUserHasVoted() {
        return userHasVoted;
    }

    public void setUserHasVoted(boolean userHasVoted) {
        this.userHasVoted = userHasVoted;
    }

    public String getUserSelectedOption() {
        return userSelectedOption;
    }

    public void setUserSelectedOption(String userSelectedOption) {
        this.userSelectedOption = userSelectedOption;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
