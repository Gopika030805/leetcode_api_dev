package com.leetcode.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.leetcode.api.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.*;

/**
 * Service class to fetch LeetCode user statistics via GraphQL API.
 */
@Service
public class LeetCodeService {
    
    private static final Logger logger = LoggerFactory.getLogger(LeetCodeService.class);
    private static final String LEETCODE_GRAPHQL_URL = "https://leetcode.com/graphql/";
    
    private final WebClient webClient;
    
    @Autowired
    public LeetCodeService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl(LEETCODE_GRAPHQL_URL)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.USER_AGENT, "Mozilla/5.0")
                .build();
    }
    
    /**
     * Fetches LeetCode user statistics for the given username.
     * Makes a single GraphQL request to get all required data.
     *
     * @param username LeetCode username
     * @return LeetCodeResponse with statistics grouped by language
     */
    public LeetCodeResponse getUserStatistics(String username) {
        logger.info("Fetching statistics for username: {}", username);
        
        try {
            // Build GraphQL query - get submissions and languages
            String graphQLQuery = buildGraphQLQuery();
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query", graphQLQuery);
            requestBody.put("variables", Map.of("username", username));
            
            logger.debug("GraphQL Query: {}", graphQLQuery);
            
            // Make GraphQL request using JsonNode for flexible parsing
            JsonNode root = webClient.post()
                    .uri("")
                    .body(BodyInserters.fromValue(requestBody))
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), 
                            clientResponse -> {
                                logger.error("HTTP error: {}", clientResponse.statusCode());
                                return clientResponse.bodyToMono(String.class)
                                    .doOnNext(errorBody -> logger.error("LeetCode API error response: {}", errorBody))
                                    .map(errorBody -> new RuntimeException("HTTP " + clientResponse.statusCode() + " error from LeetCode API: " + 
                                        (errorBody != null ? errorBody : "No error body")))
                                    .switchIfEmpty(Mono.just(new RuntimeException("HTTP " + clientResponse.statusCode() + " error from LeetCode API")));
                            })
                    .bodyToMono(JsonNode.class)
                    .doOnNext(r -> logger.debug("Response received from LeetCode"))
                    .doOnError(error -> logger.error("Error in WebClient call: ", error))
                    .block();
            
            if (root == null) {
                logger.error("Empty response from LeetCode for username: {}", username);
                throw new RuntimeException("Empty response from LeetCode API");
            }
            
            // Check for GraphQL errors
            if (root.has("errors")) {
                String errorMsg = root.get("errors").toString();
                logger.error("GraphQL errors: {}", errorMsg);
                throw new RuntimeException("GraphQL error: " + errorMsg);
            }
            
            JsonNode data = root.path("data").path("matchedUser");
            if (data.isMissingNode()) {
                logger.warn("No matchedUser found for username: {}", username);
                throw new RuntimeException("User not found or no data available");
            }
            
            // Get recent submissions to get language and problem mapping
            JsonNode submissionsData = null;
            try {
                submissionsData = getRecentSubmissions(username);
                logger.info("Successfully fetched recent submissions");
            } catch (Exception e) {
                logger.warn("Could not fetch recent submissions: {}", e.getMessage());
            }
            
            // Transform response
            return transformResponse(data, submissionsData, username);
            
        } catch (RuntimeException e) {
            logger.error("RuntimeException for username {}: {}", username, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error fetching statistics for username: {}", username, e);
            throw new RuntimeException("Failed to fetch LeetCode statistics: " + 
                (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), e);
        }
    }
    
    /**
     * Builds the GraphQL query to fetch user statistics.
     * Gets user stats and language problem counts.
     */
    private String buildGraphQLQuery() {
        return """
            query getUserProfile($username: String!) {
              matchedUser(username: $username) {
                username
                submitStatsGlobal {
                  acSubmissionNum {
                    difficulty
                    count
                  }
                }
                languageProblemCount {
                  languageName
                  problemsSolved
                }
              }
            }
            """;
    }
    
    /**
     * Builds a GraphQL query to get recent submissions with language info.
     */
    private String buildRecentSubmissionsQuery() {
        return """
            query getRecentSubmissions($username: String!) {
              matchedUser(username: $username) {
                recentSubmissionList(limit: 1000) {
                  titleSlug
                  lang
                  statusDisplay
                }
              }
            }
            """;
    }
    
    /**
     * Gets recent submissions for the user.
     */
    private JsonNode getRecentSubmissions(String username) {
        try {
            String query = buildRecentSubmissionsQuery();
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query", query);
            requestBody.put("variables", Map.of("username", username));
            
            logger.debug("Fetching recent submissions with query: {}", query);
            
            JsonNode root = webClient.post()
                    .uri("")
                    .body(BodyInserters.fromValue(requestBody))
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(), 
                            clientResponse -> {
                                logger.error("HTTP error fetching submissions: {}", clientResponse.statusCode());
                                return clientResponse.bodyToMono(String.class)
                                    .doOnNext(errorBody -> logger.error("Error response: {}", errorBody))
                                    .map(errorBody -> new RuntimeException("HTTP " + clientResponse.statusCode() + " error: " + errorBody))
                                    .switchIfEmpty(Mono.just(new RuntimeException("HTTP " + clientResponse.statusCode() + " error")));
                            })
                    .bodyToMono(JsonNode.class)
                    .block();
            
            if (root != null) {
                if (root.has("errors")) {
                    logger.error("GraphQL errors in submissions query: {}", root.get("errors"));
                    return null;
                }
                if (root.has("data")) {
                    JsonNode matchedUser = root.path("data").path("matchedUser");
                    if (!matchedUser.isMissingNode()) {
                        return matchedUser;
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Exception fetching recent submissions: ", e);
        }
        return null;
    }
    
    /**
     * Transforms the GraphQL response to the required JSON format.
     * Groups problems by language with difficulty counts nested inside.
     * Only includes languages that the user has actually solved problems in.
     */
    private LeetCodeResponse transformResponse(JsonNode data, JsonNode submissionsData, String username) {
        String actualUsername = data.path("username").asText(username);
        
        // Get total solved from overall submissions
        int totalSolved = 0;
        JsonNode submitStats = data.path("submitStatsGlobal").path("acSubmissionNum");
        if (submitStats.isArray() && submitStats.size() > 0) {
            // First element is usually "All" which has the total count
            totalSolved = submitStats.get(0).path("count").asInt(0);
        }
        
        Map<String, LanguageStats> languagesMap = new HashMap<>();
        
        // Get recent submissions from separate call or from main data
        JsonNode recentSubmissions = null;
        if (submissionsData != null && !submissionsData.isMissingNode()) {
            recentSubmissions = submissionsData.path("recentSubmissionList");
            logger.info("Found recent submissions in separate call: {}", recentSubmissions.isArray() ? recentSubmissions.size() : "not an array");
        } else {
            // Fallback to main data if available
            recentSubmissions = data.path("recentSubmissionList");
            logger.info("Using recent submissions from main data: {}", recentSubmissions.isArray() ? recentSubmissions.size() : "not an array");
        }
        
        if (recentSubmissions != null && recentSubmissions.isArray() && recentSubmissions.size() > 0) {
            logger.info("Processing {} submissions", recentSubmissions.size());
            
            // Get unique problem slugs to query their difficulties
            Set<String> problemSlugs = new HashSet<>();
            Map<String, Set<String>> languageToProblems = new HashMap<>(); // lang -> set of problem slugs
            
            for (JsonNode submission : recentSubmissions) {
                // Only process accepted submissions
                String status = submission.path("statusDisplay").asText();
                if (!"Accepted".equals(status)) {
                    continue;
                }
                
                String lang = submission.path("lang").asText();
                String titleSlug = submission.path("titleSlug").asText();
                
                if (lang != null && !lang.isEmpty() && titleSlug != null && !titleSlug.isEmpty()) {
                    lang = lang.toLowerCase();
                    problemSlugs.add(titleSlug);
                    languageToProblems.computeIfAbsent(lang, k -> new HashSet<>()).add(titleSlug);
                }
            }
            
            logger.info("Found {} unique problems across {} languages", problemSlugs.size(), languageToProblems.size());
            
            // Query problems to get their difficulties in batches
            if (!problemSlugs.isEmpty()) {
                logger.info("Querying difficulties for {} problems", problemSlugs.size());
                Map<String, String> problemDifficultyMap = queryProblemDifficulties(new ArrayList<>(problemSlugs));
                logger.info("Retrieved difficulties for {} problems", problemDifficultyMap.size());
                
                // Aggregate by language and difficulty
                for (Map.Entry<String, Set<String>> entry : languageToProblems.entrySet()) {
                    String lang = entry.getKey();
                    LanguageStats langStats = new LanguageStats();
                    
                    for (String problemSlug : entry.getValue()) {
                        String difficulty = problemDifficultyMap.get(problemSlug);
                        if (difficulty != null) {
                            switch (difficulty.toLowerCase()) {
                                case "easy" -> langStats.incrementEasy();
                                case "medium" -> langStats.incrementMedium();
                                case "hard" -> langStats.incrementHard();
                            }
                        }
                    }
                    
                    // Only add language if user has solved at least one problem in it
                    if (langStats.getEasy() > 0 || langStats.getMedium() > 0 || langStats.getHard() > 0) {
                        languagesMap.put(lang, langStats);
                        logger.info("Language {}: easy={}, medium={}, hard={}", 
                            lang, langStats.getEasy(), langStats.getMedium(), langStats.getHard());
                    }
                }
            } else {
                logger.warn("No problem slugs found from submissions");
            }
        } else {
            logger.warn("No recent submissions found or submissions is not an array");
        }
        
        LeetCodeResponse response = new LeetCodeResponse();
        response.setUsername(actualUsername);
        response.setTotalSolved(totalSolved);
        response.setLanguages(languagesMap);
        return response;
    }
    
    /**
     * Queries problem difficulties for given problem slugs.
     * Makes multiple calls in batches to get all difficulties.
     */
    private Map<String, String> queryProblemDifficulties(List<String> problemSlugs) {
        Map<String, String> difficultyMap = new HashMap<>();
        
        if (problemSlugs.isEmpty()) {
            return difficultyMap;
        }
        
        // Process in batches to avoid query size limits
        int batchSize = 50;
        for (int i = 0; i < problemSlugs.size(); i += batchSize) {
            int end = Math.min(i + batchSize, problemSlugs.size());
            List<String> batch = problemSlugs.subList(i, end);
            
            try {
                // Build query with aliases for this batch
                StringBuilder queryBuilder = new StringBuilder("query getProblems(");
                StringBuilder queryBody = new StringBuilder();
                Map<String, Object> variables = new HashMap<>();
                
                for (int j = 0; j < batch.size(); j++) {
                    String alias = "p" + j;
                    String slug = batch.get(j);
                    queryBuilder.append("$").append(alias).append(": String!");
                    if (j < batch.size() - 1) {
                        queryBuilder.append(" ");
                    }
                    queryBody.append(alias).append(": question(titleSlug: $").append(alias).append(") { difficulty } ");
                    variables.put(alias, slug);
                }
                
                queryBuilder.append(") { ").append(queryBody).append("}");
                
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("query", queryBuilder.toString());
                requestBody.put("variables", variables);
                
                JsonNode root = webClient.post()
                        .uri("")
                        .body(BodyInserters.fromValue(requestBody))
                        .retrieve()
                        .bodyToMono(JsonNode.class)
                        .block();
                
                if (root != null && root.has("data")) {
                    JsonNode data = root.path("data");
                    for (int j = 0; j < batch.size(); j++) {
                        String alias = "p" + j;
                        String slug = batch.get(j);
                        JsonNode problem = data.path(alias);
                        if (!problem.isMissingNode()) {
                            String difficulty = problem.path("difficulty").asText();
                            if (difficulty != null && !difficulty.isEmpty()) {
                                difficultyMap.put(slug, difficulty);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                logger.warn("Could not fetch problem difficulties for batch starting at {}: {}", i, e.getMessage());
            }
        }
        
        return difficultyMap;
    }
}

