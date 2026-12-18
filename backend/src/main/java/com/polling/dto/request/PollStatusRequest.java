package com.polling.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

/**
 * Payload for toggling a poll's active status.
 */
public class PollStatusRequest {

    @NotNull(message = "isActive status is required")
    @JsonProperty("isActive")
    @JsonAlias("active")
    private Boolean isActive;

    @JsonProperty("isActive")
    public Boolean getIsActive() {
        return isActive;
    }

    @JsonProperty("isActive")
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
