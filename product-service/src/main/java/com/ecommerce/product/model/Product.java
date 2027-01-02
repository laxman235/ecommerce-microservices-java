package com.ecommerce.product.model;

import com.ecommerce.common.Money;

import java.time.Instant;

/**
 * WHAT: One catalogue product. sku is the business key (unique per
 *       product), price is the common Money type (never double).
 * WHY: Immutable record = thread-safe; stock changes create a copy via
 *      withStock, so no half-updated product is ever visible.
 */
public record Product(
        long id,
        String sku,
        String name,
        String category,
        Money price,
        int stockQuantity,
        boolean active,
        Instant createdAt) {

    /** Copy with a new stock level (used by stock adjustment). */
    public Product withStock(int newStock) {
        return new Product(id, sku, name, category, price, newStock, active, createdAt);
    }

    /** Copy marked inactive: hidden from shoppers, kept for order history. */
    public Product deactivated() {
        return new Product(id, sku, name, category, price, stockQuantity, false, createdAt);
    }

    public boolean inStock() {
        return active && stockQuantity > 0;
    }
}
