package com.ecommerce.product.repository;

import com.ecommerce.product.model.Product;

import java.util.List;
import java.util.Optional;

/**
 * WHAT: Storage contract for products.
 * WHY: Service depends on this interface, not a database — in-memory
 *      today, Spring Data JPA later, no service/controller changes.
 */
public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findById(long id);
    Optional<Product> findBySku(String sku);
    List<Product> findAll();
}
