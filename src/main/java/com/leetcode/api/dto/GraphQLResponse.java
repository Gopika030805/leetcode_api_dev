package com.leetcode.api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO for GraphQL response from LeetCode API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GraphQLResponse {
    
    @JsonProperty("data")
    private Data data;
    
    public Data getData() {
        return data;
    }
    
    public void setData(Data data) {
        this.data = data;
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Data {
        
        @JsonProperty("matchedUser")
        private MatchedUser matchedUser;
        
        public MatchedUser getMatchedUser() {
            return matchedUser;
        }
        
        public void setMatchedUser(MatchedUser matchedUser) {
            this.matchedUser = matchedUser;
        }
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MatchedUser {
        
        @JsonProperty("username")
        private String username;
        
        @JsonProperty("submitStatsGlobal")
        private SubmitStatsGlobal submitStatsGlobal;
        
        @JsonProperty("recentAcSubmissionList")
        private List<RecentSubmission> recentAcSubmissionList;
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public SubmitStatsGlobal getSubmitStatsGlobal() {
            return submitStatsGlobal;
        }
        
        public void setSubmitStatsGlobal(SubmitStatsGlobal submitStatsGlobal) {
            this.submitStatsGlobal = submitStatsGlobal;
        }
        
        public List<RecentSubmission> getRecentAcSubmissionList() {
            return recentAcSubmissionList;
        }
        
        public void setRecentAcSubmissionList(List<RecentSubmission> recentAcSubmissionList) {
            this.recentAcSubmissionList = recentAcSubmissionList;
        }
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RecentSubmission {
        
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("title")
        private String title;
        
        @JsonProperty("titleSlug")
        private String titleSlug;
        
        @JsonProperty("timestamp")
        private String timestamp;
        
        @JsonProperty("statusDisplay")
        private String statusDisplay;
        
        @JsonProperty("lang")
        private String lang;
        
        public String getId() {
            return id;
        }
        
        public void setId(String id) {
            this.id = id;
        }
        
        public String getTitle() {
            return title;
        }
        
        public void setTitle(String title) {
            this.title = title;
        }
        
        public String getTitleSlug() {
            return titleSlug;
        }
        
        public void setTitleSlug(String titleSlug) {
            this.titleSlug = titleSlug;
        }
        
        public String getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }
        
        public String getStatusDisplay() {
            return statusDisplay;
        }
        
        public void setStatusDisplay(String statusDisplay) {
            this.statusDisplay = statusDisplay;
        }
        
        public String getLang() {
            return lang;
        }
        
        public void setLang(String lang) {
            this.lang = lang;
        }
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SubmitStatsGlobal {
        
        @JsonProperty("acSubmissionNum")
        private List<Submission> acSubmissionNum;
        
        public List<Submission> getAcSubmissionNum() {
            return acSubmissionNum;
        }
        
        public void setAcSubmissionNum(List<Submission> acSubmissionNum) {
            this.acSubmissionNum = acSubmissionNum;
        }
    }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Submission {
        
        @JsonProperty("difficulty")
        private String difficulty;
        
        @JsonProperty("count")
        private Integer count;
        
        @JsonProperty("submissions")
        private Integer submissions;
        
        public String getDifficulty() {
            return difficulty;
        }
        
        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
        }
        
        public Integer getCount() {
            return count;
        }
        
        public void setCount(Integer count) {
            this.count = count;
        }
        
        public Integer getSubmissions() {
            return submissions;
        }
        
        public void setSubmissions(Integer submissions) {
            this.submissions = submissions;
        }
    }
}

