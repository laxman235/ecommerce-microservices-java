package com.ecommerce.product.dto;

import com.ecommerce.product.model.Product;

import java.time.Instant;

/**
 * WHAT: Request/response shapes for the product REST API.
 * WHY: DTOs separate the API contract from storage; price travels as
 *      amount + currency strings so JSON never loses decimal precision
 *      the way a JSON number (double) could.
 */
public final class ProductDtos {

    private ProductDtos() { }

    /** Body of POST /api/products, e.g. priceAmount "499.00", currency "INR". */
    public record CreateProductRequest(
            String sku,
            String name,
            String category,
            String priceAmount,
            String currency,
            int stockQuantity) { }

    /** Body of POST /api/products/{id}/stock; delta may be negative. */
    public record AdjustStockRequest(int delta) { }

    public record ProductResponse(
            long id,
            String sku,
            String name,
            String category,
            String priceAmount,
            String currency,
            int stockQuantity,
            boolean active,
            boolean inStock,
            Instant createdAt) {

        public static ProductResponse from(Product p) {
            return new ProductResponse(p.id(), p.sku(), p.name(), p.category(),
                    p.price().amount().toPlainString(),
                    p.price().currency().getCurrencyCode(),
                    p.stockQuantity(), p.active(), p.inStock(), p.createdAt());
        }
    }
}
