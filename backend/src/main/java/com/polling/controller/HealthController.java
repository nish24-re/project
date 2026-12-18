package com.polling.controller;

import com.polling.dto.response.HealthResponse;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final MongoTemplate mongoTemplate;

    public HealthController(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> checkHealth() {
        try {
            Document ping = mongoTemplate.executeCommand(new Document("ping", 1));
            boolean ok = ping != null && Double.valueOf(1.0).equals(ping.getDouble("ok"));
            if (ok) {
                return ResponseEntity.ok(
                        new HealthResponse("UP", "UP", Instant.now(), "Backend and MongoDB are healthy")
                );
            }
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                    new HealthResponse("DOWN", "DOWN", Instant.now(), "MongoDB ping did not succeed")
            );
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                    new HealthResponse("DOWN", "DOWN", Instant.now(), "Database connectivity unavailable")
            );
        }
    }
}
