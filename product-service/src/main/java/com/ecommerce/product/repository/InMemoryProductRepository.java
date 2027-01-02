package com.ecommerce.product.repository;

import com.ecommerce.product.model.Product;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * WHAT: Thread-safe in-memory ProductRepository.
 * WHY: Run/test today without a database; ConcurrentHashMap + AtomicLong
 *      handle many simultaneous request threads safely.
 * HOW: id 0 on save means new product (assign id); otherwise update.
 */
@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final ConcurrentHashMap<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Product save(Product product) {
        Product toStore = product.id() == 0
                ? new Product(nextId.getAndIncrement(), product.sku(), product.name(),
                        product.category(), product.price(), product.stockQuantity(),
                        product.active(), product.createdAt())
                : product;
        store.put(toStore.id(), toStore);
        return toStore;
    }

    @Override
    public Optional<Product> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return store.values().stream()
                .filter(p -> p.sku().equalsIgnoreCase(sku.trim()))
                .findFirst();
    }

    @Override
    public List<Product> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Product::createdAt).reversed())
                .toList();
    }
}
