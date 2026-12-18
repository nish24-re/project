package com.polling.dto.response;

/**
 * Aggregated vote tally and percentage for a single poll option.
 */
public class OptionResultResponse {

    private String option;
    private long votes;
    private double percentage;

    public OptionResultResponse() {
    }

    public OptionResultResponse(String option, long votes, double percentage) {
        this.option = option;
        this.votes = votes;
        this.percentage = percentage;
    }

    public String getOption() {
        return option;
    }

    public void setOption(String option) {
        this.option = option;
    }

    public long getVotes() {
        return votes;
    }

    public void setVotes(long votes) {
        this.votes = votes;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
}
