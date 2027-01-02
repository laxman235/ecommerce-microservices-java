package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductDtos.CreateProductRequest;
import com.ecommerce.product.repository.InMemoryProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * WHAT: Unit tests for catalogue rules (unique SKU, price, stock guard).
 * WHY: These rules protect money and inventory correctness; they must
 *      keep working through every refactor.
 */
class ProductServiceTest {

    private ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(new InMemoryProductRepository());
    }

    private CreateProductRequest shoes() {
        return new CreateProductRequest("SHOE-001", "Running Shoes",
                "Footwear", "1999.00", "INR", 10);
    }

    @Test
    void createStoresExactPriceAndStock() {
        var created = service.create(shoes());
        assertTrue(created.id() > 0);
        assertEquals("1999.00", created.priceAmount());
        assertEquals("INR", created.currency());
        assertTrue(created.inStock());
    }

    @Test
    void duplicateSkuIsRejected() {
        service.create(shoes());
        assertThrows(IllegalStateException.class, () -> service.create(shoes()));
    }

    @Test
    void invalidPriceIsRejected() {
        var bad = new CreateProductRequest("X-1", "Thing", "Misc",
                "0", "INR", 1);
        assertThrows(IllegalArgumentException.class, () -> service.create(bad));
    }

    @Test
    void stockCannotGoNegative() {
        var created = service.create(shoes());
        assertEquals(7, service.adjustStock(created.id(), -3).stockQuantity());
        assertThrows(IllegalStateException.class,
                () -> service.adjustStock(created.id(), -8));
    }

    @Test
    void deactivateHidesFromSearch() {
        var created = service.create(shoes());
        service.deactivate(created.id());
        assertTrue(service.search(null, null, true).isEmpty());
        assertFalse(service.getById(created.id()).active());
    }

    @Test
    void missingProductThrows() {
        assertThrows(NoSuchElementException.class, () -> service.getById(999));
    }
}
