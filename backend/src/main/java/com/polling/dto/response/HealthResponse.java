package com.polling.dto.response;

import java.time.Instant;

/**
 * Backend and MongoDB health status response.
 */
public class HealthResponse {

    private String status;
    private String database;
    private Instant timestamp;
    private String message;

    public HealthResponse() {
    }

    public HealthResponse(String status, String database, Instant timestamp, String message) {
        this.status = status;
        this.database = database;
        this.timestamp = timestamp;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDatabase() {
        return database;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
