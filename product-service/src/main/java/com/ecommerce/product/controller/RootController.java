package com.ecommerce.product.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * WHAT: Root endpoint (GET /) returning service status as JSON.
 * WHY: Opening the deployed backend URL in a browser showed Spring's
 *      Whitelabel Error page because no handler existed for "/".
 *      A friendly root response proves the service is up and tells
 *      visitors where the real APIs live.
 * HOW: A plain @RestController returning a Map, which Spring
 *      serializes to JSON automatically. No business logic here.
 */
@RestController
public class RootController {

    @GetMapping("/")
    public Map<String, Object> root() {
        return Map.of(
                "status", "UP",
                "service", "ecommerce-product-service",
                "health", "/actuator/health",
                "apis", List.of(
                        "GET /api/products",
                        "POST /api/products",
                        "GET /api/products/{id}",
                        "POST /api/products/{id}/stock",
                        "POST /api/products/{id}/deactivate"));
    }
}
