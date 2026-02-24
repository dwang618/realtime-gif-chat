package com.umee.chat.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class HttpCorsConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;


    // Configure CORS for /api/** endpoints, allowing specified origins and HTTP methods
    public HttpCorsConfig(@Value("${app.websocket.allowed-origins:*}") String[] allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
            .addMapping("/api/**")
            .allowedOriginPatterns(allowedOrigins)
            .allowedMethods("GET", "POST", "OPTIONS")
            .allowCredentials(false);
    }
}