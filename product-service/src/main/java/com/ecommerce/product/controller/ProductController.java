package com.ecommerce.product.controller;

import com.ecommerce.product.dto.ProductDtos.AdjustStockRequest;
import com.ecommerce.product.dto.ProductDtos.CreateProductRequest;
import com.ecommerce.product.dto.ProductDtos.ProductResponse;
import com.ecommerce.product.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * WHAT: REST endpoints for products under /api/products.
 * WHY: Thin HTTP layer; all rules live in ProductService.
 * HOW: POST create (201), GET search/list, GET /{id},
 *      POST /{id}/stock adjust stock, POST /{id}/deactivate.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public List<ProductResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "true") boolean onlyActive) {
        return service.search(keyword, category, onlyActive);
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable long id) {
        return service.getById(id);
    }

    @PostMapping("/{id}/stock")
    public ProductResponse adjustStock(@PathVariable long id,
                                       @RequestBody AdjustStockRequest request) {
        return service.adjustStock(id, request.delta());
    }

    @PostMapping("/{id}/deactivate")
    public ProductResponse deactivate(@PathVariable long id) {
        return service.deactivate(id);
    }
}
