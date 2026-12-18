package com.polling.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

/**
 * Payload for casting a vote in a poll.
 */
public class VoteRequest {

    @NotBlank(message = "Selected option is required")
    @JsonAlias("option")
    private String selectedOption;

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }
}
