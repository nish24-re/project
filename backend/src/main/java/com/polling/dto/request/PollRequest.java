package com.polling.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Payload for creating or updating a poll.
 */
public class PollRequest {

    @NotBlank(message = "Poll question is required")
    @Size(min = 5, max = 300, message = "Poll question must be between 5 and 300 characters")
    private String question;

    @Size(max = 600, message = "Description must not exceed 600 characters")
    private String description;

    @NotEmpty(message = "At least two poll options are required")
    @Size(min = 2, max = 15, message = "A poll must have between 2 and 15 options")
    private List<String> options;

    @JsonProperty("isActive")
    @JsonAlias("active")
    private Boolean isActive = Boolean.TRUE;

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

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    @JsonProperty("isActive")
    public Boolean getIsActive() {
        return isActive;
    }

    @JsonProperty("isActive")
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
