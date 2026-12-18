package com.polling.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Admin dashboard metrics calculated dynamically from MongoDB collections.
 */
public class AdminStatsResponse {

    private long totalPolls;
    private long activePolls;
    private long inactivePolls;
    private long totalUsers;
    private long totalVotes;
    private double averageVotesPerPoll;
    private List<PollParticipationSummary> pollParticipation;

    public static class PollParticipationSummary {
        private String pollId;
        private String question;

        @JsonProperty("isActive")
        private boolean isActive;

        private long totalVotes;
        private double participationPercentage;

        public PollParticipationSummary() {
        }

        public PollParticipationSummary(
                String pollId,
                String question,
                boolean isActive,
                long totalVotes,
                double participationPercentage
        ) {
            this.pollId = pollId;
            this.question = question;
            this.isActive = isActive;
            this.totalVotes = totalVotes;
            this.participationPercentage = participationPercentage;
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

        public double getParticipationPercentage() {
            return participationPercentage;
        }

        public void setParticipationPercentage(double participationPercentage) {
            this.participationPercentage = participationPercentage;
        }
    }

    public long getTotalPolls() {
        return totalPolls;
    }

    public void setTotalPolls(long totalPolls) {
        this.totalPolls = totalPolls;
    }

    public long getActivePolls() {
        return activePolls;
    }

    public void setActivePolls(long activePolls) {
        this.activePolls = activePolls;
    }

    public long getInactivePolls() {
        return inactivePolls;
    }

    public void setInactivePolls(long inactivePolls) {
        this.inactivePolls = inactivePolls;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalVotes() {
        return totalVotes;
    }

    public void setTotalVotes(long totalVotes) {
        this.totalVotes = totalVotes;
    }

    public double getAverageVotesPerPoll() {
        return averageVotesPerPoll;
    }

    public void setAverageVotesPerPoll(double averageVotesPerPoll) {
        this.averageVotesPerPoll = averageVotesPerPoll;
    }

    public List<PollParticipationSummary> getPollParticipation() {
        return pollParticipation;
    }

    public void setPollParticipation(List<PollParticipationSummary> pollParticipation) {
        this.pollParticipation = pollParticipation;
    }
}
