package com.ecommerce.product.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WHAT: CORS rules so the GitHub Pages UI can call this API from a browser.
 * WHY: Browsers block cross-origin calls by default; UI origin
 *      (https://laxman235.github.io) differs from the Render API origin.
 * HOW: Allowed origins come from CORS_ALLOWED_ORIGINS env var
 *      (comma-separated), defaulting to GitHub Pages + local Vite dev.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${CORS_ALLOWED_ORIGINS:https://laxman235.github.io,http://localhost:5173,http://localhost:5174}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins.split(","))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
