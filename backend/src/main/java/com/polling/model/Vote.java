package com.polling.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Vote document persisted in the {@code votes} collection.
 * Enforces one vote per user per poll at the database level via unique compound index.
 */
@Document(collection = "votes")
@CompoundIndex(name = "unique_user_poll_vote", def = "{'userId': 1, 'pollId': 1}", unique = true)
public class Vote {

    @Id
    private String id;

    @Indexed
    private String userId;

    @Indexed
    private String pollId;

    private String selectedOption;

    private Instant createdAt;

    public Vote() {
    }

    public Vote(String userId, String pollId, String selectedOption, Instant createdAt) {
        this.userId = userId;
        this.pollId = pollId;
        this.selectedOption = selectedOption;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPollId() {
        return pollId;
    }

    public void setPollId(String pollId) {
        this.pollId = pollId;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
