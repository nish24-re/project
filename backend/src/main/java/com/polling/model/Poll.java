package com.polling.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Poll document persisted in the {@code polls} collection.
 */
@Document(collection = "polls")
public class Poll {

    @Id
    private String id;

    private String question;

    private String description;

    private List<String> options = new ArrayList<>();

    private String createdBy;

    private String createdByUsername;

    @Indexed
    private boolean isActive;

    private Instant createdAt;

    private Instant updatedAt;

    public Poll() {
    }

    public Poll(
            String question,
            String description,
            List<String> options,
            String createdBy,
            String createdByUsername,
            boolean isActive,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.question = question;
        this.description = description;
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
        this.createdBy = createdBy;
        this.createdByUsername = createdByUsername;
        this.isActive = isActive;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByUsername() {
        return createdByUsername;
    }

    public void setCreatedByUsername(String createdByUsername) {
        this.createdByUsername = createdByUsername;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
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
