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
import org.springframework.data.mongodb.core.index.IndexField;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.stereotype.Component;

import java.util.List;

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
        ensureUniqueIndex(
                User.class,
                new Index().on("username", Sort.Direction.ASC).unique().named("unique_username"),
                List.of("username")
        );
        ensureUniqueIndex(
                User.class,
                new Index().on("email", Sort.Direction.ASC).unique().named("unique_email"),
                List.of("email")
        );
        ensureUniqueIndex(
                Vote.class,
                new Index().on("userId", Sort.Direction.ASC)
                        .on("pollId", Sort.Direction.ASC)
                        .unique()
                        .named("unique_user_poll_vote"),
                List.of("userId", "pollId")
        );
        log.info("Verified MongoDB unique indexes for users and votes collections");
    }

    private void ensureUniqueIndex(Class<?> entityClass, Index index, List<String> expectedFields) {
        IndexOperations indexOps = mongoTemplate.indexOps(entityClass);
        boolean alreadyPresent = indexOps.getIndexInfo().stream()
                .filter(IndexInfo::isUnique)
                .anyMatch(info -> info.getIndexFields().stream()
                        .map(IndexField::getKey)
                        .toList()
                        .equals(expectedFields));
        if (!alreadyPresent) {
            indexOps.createIndex(index);
        }
    }
}
