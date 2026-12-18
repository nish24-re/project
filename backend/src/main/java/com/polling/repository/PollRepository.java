package com.polling.repository;

import com.polling.model.Poll;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PollRepository extends MongoRepository<Poll, String> {

    List<Poll> findByIsActiveTrueOrderByCreatedAtDesc();

    List<Poll> findAllByOrderByCreatedAtDesc();

    long countByIsActiveTrue();
}
