package com.ecommerce.product.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHAT: Tests the root endpoint response.
 * WHY: The deployed URL must not show Whitelabel Error again.
 * HOW: Calls the controller directly and checks status/service/apis.
 */
class RootControllerTest {

    @Test
    void rootReturnsUpStatusAndApiPaths() {
        var body = new RootController().root();
        assertEquals("UP", body.get("status"));
        assertEquals("ecommerce-product-service", body.get("service"));
        assertTrue(body.get("apis").toString().contains("/api/products"));
    }
}
