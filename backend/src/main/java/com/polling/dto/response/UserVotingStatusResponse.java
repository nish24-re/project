package com.polling.dto.response;

import java.util.List;

/**
 * Aggregated voting status overview for the authenticated user.
 */
public class UserVotingStatusResponse {

    private long activePollsCount;
    private long votedActivePollsCount;
    private long pendingActivePollsCount;
    private long totalVotesCast;
    private List<UserVotingStatusItem> items;

    public UserVotingStatusResponse() {
    }

    public long getActivePollsCount() {
        return activePollsCount;
    }

    public void setActivePollsCount(long activePollsCount) {
        this.activePollsCount = activePollsCount;
    }

    public long getVotedActivePollsCount() {
        return votedActivePollsCount;
    }

    public void setVotedActivePollsCount(long votedActivePollsCount) {
        this.votedActivePollsCount = votedActivePollsCount;
    }

    public long getPendingActivePollsCount() {
        return pendingActivePollsCount;
    }

    public void setPendingActivePollsCount(long pendingActivePollsCount) {
        this.pendingActivePollsCount = pendingActivePollsCount;
    }

    public long getTotalVotesCast() {
        return totalVotesCast;
    }

    public void setTotalVotesCast(long totalVotesCast) {
        this.totalVotesCast = totalVotesCast;
    }

    public List<UserVotingStatusItem> getItems() {
        return items;
    }

    public void setItems(List<UserVotingStatusItem> items) {
        this.items = items;
    }
}
