package com.leetcode.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Swagger/OpenAPI documentation.
 */
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LeetCode API Service")
                        .version("1.0.0")
                        .description("Spring Boot REST API to fetch LeetCode user statistics using GraphQL. " +
                                   "This service makes a single GraphQL request to LeetCode's API and returns " +
                                   "statistics grouped by programming language with difficulty counts nested inside.")
                        .contact(new Contact()
                                .name("LeetCode API Service")
                                .email("support@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}


