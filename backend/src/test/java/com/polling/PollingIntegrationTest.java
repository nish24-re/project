package com.polling;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.polling.model.Poll;
import com.polling.model.Role;
import com.polling.model.User;
import com.polling.model.Vote;
import com.polling.repository.PollRepository;
import com.polling.repository.UserRepository;
import com.polling.repository.VoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PollingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PollRepository pollRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        voteRepository.deleteAll();
        pollRepository.deleteAll();
        userRepository.deleteAll();

        User admin = new User(
                "testadmin",
                "admin@test.local",
                passwordEncoder.encode("AdminPass123!"),
                Role.ADMIN,
                Instant.now()
        );
        userRepository.save(admin);

        adminToken = loginAndGetToken("testadmin", "AdminPass123!");
    }

    @Test
    void healthEndpointReportsDatabaseUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")))
                .andExpect(jsonPath("$.database", is("UP")));
    }

    @Test
    void registrationLoginAndAuthProtectionWorkProperly() throws Exception {
        // Unauthenticated requests are rejected with 401 JSON
        mockMvc.perform(get("/api/polls/active"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());

        // Registration assigns USER role and returns JWT
        String registerPayload = objectMapper.writeValueAsString(Map.of(
                "username", "alice",
                "email", "Alice@Example.com",
                "password", "Password123!"
        ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.username", is("alice")))
                .andExpect(jsonPath("$.user.email", is("alice@example.com")))
                .andExpect(jsonPath("$.user.role", is("USER")));

        // Duplicate username/email rejected with 409
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isConflict());

        // Login works by email and returns profile on /api/auth/me
        String userToken = loginAndGetToken("alice@example.com", "Password123!");

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("alice")))
                .andExpect(jsonPath("$.role", is("USER")));

        // Invalid / tampered JWT rejected with 401
        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());

        // Bad login returns 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", "alice",
                                "password", "WrongPass"
                        ))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void roleBasedAccessControlIsEnforcedAcrossApis() throws Exception {
        String userToken = registerUserAndGetToken("bob", "bob@example.com", "Password123!");

        // Admin creates active and inactive polls
        String activePollId = createPollAsAdmin("Preferred backend language?", List.of("Java", "Kotlin", "Go"), true);
        String inactivePollId = createPollAsAdmin("Archived retrospective question?", List.of("Option A", "Option B"), false);

        // Standard USER cannot access admin endpoints
        mockMvc.perform(post("/api/polls")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "question", "Unauthorized poll?",
                                "options", List.of("Yes", "No")
                        ))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/polls")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/stats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/polls/" + activePollId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("isActive", false))))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/polls/" + activePollId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isForbidden());

        // USER sees only active polls, not inactive polls
        mockMvc.perform(get("/api/polls/active")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(activePollId)))
                .andExpect(jsonPath("$[0].hasVoted", is(false)))
                .andExpect(jsonPath("$[0].totalVotes").doesNotExist());

        // USER is blocked from viewing inactive poll details, results, or voting on inactive poll
        mockMvc.perform(get("/api/polls/" + inactivePollId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/polls/" + inactivePollId + "/results")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/polls/" + inactivePollId + "/vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedOption", "Option A"))))
                .andExpect(status().isBadRequest());

        // ADMIN cannot cast votes or use user voting status endpoint
        mockMvc.perform(post("/api/polls/" + activePollId + "/vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedOption", "Java"))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/votes/my-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isForbidden());

        // ADMIN sees both active and inactive polls and admin stats
        mockMvc.perform(get("/api/polls")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/admin/stats")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPolls", is(2)))
                .andExpect(jsonPath("$.activePolls", is(1)))
                .andExpect(jsonPath("$.inactivePolls", is(1)))
                .andExpect(jsonPath("$.totalUsers", is(1)));
    }

    @Test
    void singleVoteRuleAndDynamicResultsCalculationWorkEndToEnd() throws Exception {
        String user1Token = registerUserAndGetToken("user1", "user1@example.com", "Password123!");
        String user2Token = registerUserAndGetToken("user2", "user2@example.com", "Password123!");

        String poll1Id = createPollAsAdmin("Best deployment platform?", List.of("Render", "Railway", "Fly.io"), true);
        String poll2Id = createPollAsAdmin("Preferred database?", List.of("MongoDB", "PostgreSQL"), true);

        // User 1 cannot view results before voting
        mockMvc.perform(get("/api/polls/" + poll1Id + "/results")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user1Token)))
                .andExpect(status().isForbidden());

        // Invalid option is rejected
        mockMvc.perform(post("/api/polls/" + poll1Id + "/vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user1Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedOption", "Heroku"))))
                .andExpect(status().isBadRequest());

        // User 1 votes for Render -> 100.0% of 1 vote, 50.0% participation (1 of 2 users)
        mockMvc.perform(post("/api/polls/" + poll1Id + "/vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user1Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedOption", "Render"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalVotes", is(1)))
                .andExpect(jsonPath("$.totalEligibleUsers", is(2)))
                .andExpect(jsonPath("$.participationPercentage", is(50.0)))
                .andExpect(jsonPath("$.userHasVoted", is(true)))
                .andExpect(jsonPath("$.userSelectedOption", is("Render")))
                .andExpect(jsonPath("$.results[0].option", is("Render")))
                .andExpect(jsonPath("$.results[0].votes", is(1)))
                .andExpect(jsonPath("$.results[0].percentage", is(100.0)));

        // Duplicate vote attempt by User 1 must be rejected with 409 Conflict
        mockMvc.perform(post("/api/polls/" + poll1Id + "/vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user1Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedOption", "Railway"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("You have already voted in this poll")));

        // Verify MongoDB unique compound index blocks direct duplicate inserts as well
        User user1 = userRepository.findByUsernameIgnoreCase("user1").orElseThrow();
        assertThrows(DuplicateKeyException.class, () ->
                voteRepository.save(new Vote(user1.getId(), poll1Id, "Fly.io", Instant.now())));

        // User 2 votes for Railway -> dynamic tally updates to 1 Render (50.0%), 1 Railway (50.0%), 0 Fly.io (0.0%)
        mockMvc.perform(post("/api/polls/" + poll1Id + "/vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user2Token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedOption", "Railway"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalVotes", is(2)))
                .andExpect(jsonPath("$.participationPercentage", is(100.0)))
                .andExpect(jsonPath("$.results[0].votes", is(1)))
                .andExpect(jsonPath("$.results[0].percentage", is(50.0)))
                .andExpect(jsonPath("$.results[1].votes", is(1)))
                .andExpect(jsonPath("$.results[1].percentage", is(50.0)))
                .andExpect(jsonPath("$.results[2].votes", is(0)))
                .andExpect(jsonPath("$.results[2].percentage", is(0.0)));

        // User 1 checks voting status across active polls (1 voted, 1 pending)
        mockMvc.perform(get("/api/votes/my-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user1Token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activePollsCount", is(2)))
                .andExpect(jsonPath("$.votedActivePollsCount", is(1)))
                .andExpect(jsonPath("$.pendingActivePollsCount", is(1)))
                .andExpect(jsonPath("$.totalVotesCast", is(1)))
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/api/polls/" + poll1Id + "/my-vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user1Token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasVoted", is(true)))
                .andExpect(jsonPath("$.selectedOption", is("Render")));

        mockMvc.perform(get("/api/polls/" + poll2Id + "/my-vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(user1Token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasVoted", is(false)))
                .andExpect(jsonPath("$.selectedOption", nullValue()));

        // Admin can view results at any time
        mockMvc.perform(get("/api/polls/" + poll1Id + "/results")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVotes", is(2)))
                .andExpect(jsonPath("$.userHasVoted", is(false)));
    }

    @Test
    void adminPollLifecycleUpdateToggleDeleteAndHttpErrorMapping() throws Exception {
        String userToken = registerUserAndGetToken("charlie", "charlie@example.com", "Password123!");
        String pollId = createPollAsAdmin("Sprint schedule preference?", List.of("1 week", "2 weeks"), true);

        // User casts vote for "2 weeks"
        mockMvc.perform(post("/api/polls/" + pollId + "/vote")
                        .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("selectedOption", "2 weeks"))))
                .andExpect(status().isCreated());

        // Admin cannot remove option that already has votes
        mockMvc.perform(put("/api/polls/" + pollId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "question", "Updated sprint schedule?",
                                "options", List.of("1 week", "3 weeks"),
                                "isActive", true
                        ))))
                .andExpect(status().isConflict());

        // Admin can add new options while retaining voted options
        mockMvc.perform(put("/api/polls/" + pollId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "question", "Updated sprint schedule?",
                                "description", "Team cadence vote",
                                "options", List.of("1 week", "2 weeks", "3 weeks"),
                                "isActive", true
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.question", is("Updated sprint schedule?")))
                .andExpect(jsonPath("$.options", hasSize(3)))
                .andExpect(jsonPath("$.totalVotes", is(1)));

        // Admin deactivates poll
        mockMvc.perform(patch("/api/polls/" + pollId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("isActive", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive", is(false)));

        Poll persisted = pollRepository.findById(pollId).orElseThrow();
        assertEquals(false, persisted.isActive());

        // Admin deletes poll -> cascades votes
        mockMvc.perform(delete("/api/polls/" + pollId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk());

        assertEquals(0L, pollRepository.count());
        assertEquals(0L, voteRepository.countByPollId(pollId));

        mockMvc.perform(get("/api/polls/" + pollId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNotFound());

        // Whitespace-padded short poll question is rejected with 400
        mockMvc.perform(post("/api/polls")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "question", "  abc  ",
                                "options", List.of("Yes", "No")
                        ))))
                .andExpect(status().isBadRequest());

        // Unauthenticated wrong HTTP method on POST-only endpoint returns 401; authenticated returns 405
        mockMvc.perform(get("/api/auth/login"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/auth/login")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(get("/api/nonexistent-endpoint")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNotFound());
    }

    @Test
    void concurrentDuplicateVotesAllowOnlyOneVotePerUserPerPoll() throws Exception {
        String userToken = registerUserAndGetToken("dave", "dave@example.com", "Password123!");
        String pollId = createPollAsAdmin("Concurrent vote check?", List.of("Alpha", "Beta"), true);

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Callable<Integer> voteTask = () -> {
                readyLatch.countDown();
                startLatch.await();
                MvcResult res = mockMvc.perform(post("/api/polls/" + pollId + "/vote")
                                .header(HttpHeaders.AUTHORIZATION, bearer(userToken))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(Map.of("selectedOption", "Alpha"))))
                        .andReturn();
                return res.getResponse().getStatus();
            };

            Future<Integer> f1 = executor.submit(voteTask);
            Future<Integer> f2 = executor.submit(voteTask);
            readyLatch.await();
            startLatch.countDown();

            List<Integer> statuses = List.of(f1.get(), f2.get()).stream().sorted().toList();
            assertEquals(List.of(201, 409), statuses);
            assertEquals(1L, voteRepository.countByPollId(pollId));
        } finally {
            executor.shutdownNow();
        }
    }

    private String registerUserAndGetToken(String username, String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "email", email,
                                "password", password
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    private String loginAndGetToken(String identifier, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "identifier", identifier,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }

    private String createPollAsAdmin(String question, List<String> options, boolean isActive) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/polls")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "question", question,
                                "options", options,
                                "isActive", isActive
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asText();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
