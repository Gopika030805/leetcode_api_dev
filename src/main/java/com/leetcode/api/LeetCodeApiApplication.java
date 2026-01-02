package com.leetcode.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Main Spring Boot application class.
 */
@SpringBootApplication
public class LeetCodeApiApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(LeetCodeApiApplication.class, args);
    }
    
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}


