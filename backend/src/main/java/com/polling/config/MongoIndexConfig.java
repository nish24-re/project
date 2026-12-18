package com.polling.config;

import com.polling.model.User;
import com.polling.model.Vote;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

/**
 * Ensures critical MongoDB indexes (especially the unique compound index on userId + pollId)
 * are actively created on startup before handling traffic.
 */
@Component
@Order(1)
public class MongoIndexConfig implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(MongoIndexConfig.class);

    private final MongoTemplate mongoTemplate;

    public MongoIndexConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) {
        mongoTemplate.indexOps(User.class).ensureIndex(
                new Index().on("username", Sort.Direction.ASC).unique().named("unique_username")
        );
        mongoTemplate.indexOps(User.class).ensureIndex(
                new Index().on("email", Sort.Direction.ASC).unique().named("unique_email")
        );
        mongoTemplate.indexOps(Vote.class).ensureIndex(
                new Index().on("userId", Sort.Direction.ASC)
                        .on("pollId", Sort.Direction.ASC)
                        .unique()
                        .named("unique_user_poll_vote")
        );
        log.info("Verified MongoDB unique indexes for users and votes collections");
    }
}
