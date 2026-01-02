package com.leetcode.api.controller;

import com.leetcode.api.dto.LeetCodeResponse;
import com.leetcode.api.service.LeetCodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller for LeetCode user statistics API.
 */
@RestController
@RequestMapping("/leetcode")
@Tag(name = "LeetCode API", description = "API to fetch LeetCode user statistics")
public class LeetCodeController {
    
    private final LeetCodeService leetCodeService;
    
    @Autowired
    public LeetCodeController(LeetCodeService leetCodeService) {
        this.leetCodeService = leetCodeService;
    }
    
    /**
     * GET endpoint to fetch LeetCode user statistics.
     * 
     * @param username LeetCode username
     * @return LeetCodeResponse with statistics grouped by language and difficulty
     */
    @GetMapping("/{username}")
    @Operation(
        summary = "Get LeetCode user statistics",
        description = "Fetches LeetCode user statistics for the given username. " +
                     "Returns statistics grouped by programming language with difficulty counts nested inside each language. " +
                     "Only includes languages the user has actually solved problems in."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Successfully retrieved user statistics",
            content = @Content(schema = @Schema(implementation = LeetCodeResponse.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User not found or no data available"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    public ResponseEntity<?> getUserStatistics(
            @Parameter(description = "LeetCode username", required = true, example = "exampleUser")
            @PathVariable String username) {
        
        try {
            LeetCodeResponse response = leetCodeService.getUserStatistics(username);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            String errorMessage = e.getMessage() != null ? e.getMessage() : "Unknown error";
            org.slf4j.LoggerFactory.getLogger(LeetCodeController.class)
                .error("Error in getUserStatistics for username {}: {}", username, errorMessage, e);
            
            if (errorMessage.contains("not found") || errorMessage.contains("User not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found", "message", errorMessage));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error", "message", errorMessage));
        } catch (Exception e) {
            String errorMessage = e.getMessage() != null ? e.getMessage() : "Unknown error";
            org.slf4j.LoggerFactory.getLogger(LeetCodeController.class)
                .error("Unexpected error in getUserStatistics for username {}: {}", username, errorMessage, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error", "message", errorMessage));
        }
    }
}

