package com.leetcode.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.HashMap;
import java.util.Map;

/**
 * DTO representing the LeetCode user statistics response.
 * Groups problems by language, with difficulty counts nested inside each language.
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(description = "LeetCode user statistics grouped by language and difficulty")
public class LeetCodeResponse {
    
    @Schema(description = "LeetCode username", example = "exampleUser")
    private String username;
    
    @Schema(description = "Total number of problems solved", example = "523")
    private Integer totalSolved;
    
    @Schema(description = "Statistics grouped by programming language, with difficulty counts nested inside", 
            example = "{\"python\": {\"easy\": 120, \"medium\": 40, \"hard\": 18}, \"java\": {\"easy\": 90, \"medium\": 35, \"hard\": 20}}")
    private Map<String, LanguageStats> languages;
    
    public LeetCodeResponse() {
        this.languages = new HashMap<>();
    }
    
    public LeetCodeResponse(String username, Integer totalSolved) {
        this.username = username;
        this.totalSolved = totalSolved;
        this.languages = new HashMap<>();
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public Integer getTotalSolved() {
        return totalSolved;
    }
    
    public void setTotalSolved(Integer totalSolved) {
        this.totalSolved = totalSolved;
    }
    
    public Map<String, LanguageStats> getLanguages() {
        return languages;
    }
    
    public void setLanguages(Map<String, LanguageStats> languages) {
        this.languages = languages;
    }
}


