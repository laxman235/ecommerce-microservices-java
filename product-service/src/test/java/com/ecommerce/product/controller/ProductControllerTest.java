package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductDtos.CreateProductRequest;
import com.ecommerce.product.repository.InMemoryProductRepository;
import com.ecommerce.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** WHAT: Controller contract test — create must answer 201 + product. */
class ProductControllerTest {

    @Test
    void createReturns201() {
        var controller = new ProductController(
                new ProductService(new InMemoryProductRepository()));
        var response = controller.create(new CreateProductRequest(
                "PHONE-001", "Smartphone", "Electronics",
                "14999.00", "INR", 5));
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("PHONE-001", response.getBody().sku());
    }
}
