package com.leetcode.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO representing difficulty statistics for a specific programming language.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Difficulty statistics for a programming language")
public class LanguageStats {
    
    @Schema(description = "Number of easy problems solved", example = "120")
    private Integer easy;
    
    @Schema(description = "Number of medium problems solved", example = "40")
    private Integer medium;
    
    @Schema(description = "Number of hard problems solved", example = "18")
    private Integer hard;
    
    public LanguageStats() {
        this.easy = 0;
        this.medium = 0;
        this.hard = 0;
    }
    
    public LanguageStats(Integer easy, Integer medium, Integer hard) {
        this.easy = easy;
        this.medium = medium;
        this.hard = hard;
    }
    
    public Integer getEasy() {
        return easy;
    }
    
    public void setEasy(Integer easy) {
        this.easy = easy;
    }
    
    public Integer getMedium() {
        return medium;
    }
    
    public void setMedium(Integer medium) {
        this.medium = medium;
    }
    
    public Integer getHard() {
        return hard;
    }
    
    public void setHard(Integer hard) {
        this.hard = hard;
    }
    
    public void incrementEasy() {
        this.easy = (this.easy == null ? 0 : this.easy) + 1;
    }
    
    public void incrementMedium() {
        this.medium = (this.medium == null ? 0 : this.medium) + 1;
    }
    
    public void incrementHard() {
        this.hard = (this.hard == null ? 0 : this.hard) + 1;
    }
}


