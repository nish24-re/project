package com.polling.repository;

import com.polling.model.Vote;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface VoteRepository extends MongoRepository<Vote, String> {

    Optional<Vote> findByUserIdAndPollId(String userId, String pollId);

    boolean existsByUserIdAndPollId(String userId, String pollId);

    List<Vote> findByUserIdOrderByCreatedAtDesc(String userId);

    List<Vote> findByPollId(String pollId);

    long countByPollId(String pollId);

    void deleteByPollId(String pollId);
}
