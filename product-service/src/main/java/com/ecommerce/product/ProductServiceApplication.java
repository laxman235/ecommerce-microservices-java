package com.ecommerce.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WHAT: Entry point of the product-service microservice.
 * WHY: @SpringBootApplication enables auto-configuration + component
 *      scanning; embedded Tomcat serves the REST API on the yml port.
 */
@SpringBootApplication
public class ProductServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}
