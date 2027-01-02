package com.ecommerce.product.service;

import com.ecommerce.common.Money;
import com.ecommerce.product.dto.ProductDtos.CreateProductRequest;
import com.ecommerce.product.dto.ProductDtos.ProductResponse;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * WHAT: Business rules for the catalogue (unique SKU, valid price/stock,
 *       stock never negative, deactivate instead of delete).
 * WHY: Rules live in one testable layer; the controller only does HTTP.
 * HOW: Throws IllegalArgumentException (400), NoSuchElementException
 *      (404) and IllegalStateException (409); the exception handler maps
 *      them to HTTP statuses centrally.
 */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(CreateProductRequest request) {
        requireText(request.sku(), "sku");
        requireText(request.name(), "name");
        requireText(request.category(), "category");
        if (request.stockQuantity() < 0) {
            throw new IllegalArgumentException("stockQuantity must not be negative");
        }
        Money price = parsePrice(request.priceAmount(), request.currency());
        // SKU is the business key: two products must never share one.
        if (repository.findBySku(request.sku()).isPresent()) {
            throw new IllegalStateException(
                    "Product with SKU " + request.sku() + " already exists");
        }
        Product saved = repository.save(new Product(0, request.sku().trim(),
                request.name().trim(), request.category().trim(), price,
                request.stockQuantity(), true, Instant.now()));
        return ProductResponse.from(saved);
    }

    public ProductResponse getById(long id) {
        return ProductResponse.from(findOrThrow(id));
    }

    /** Optional keyword/category filters; inactive hidden unless asked. */
    public List<ProductResponse> search(String keyword, String category,
                                        boolean onlyActive) {
        return repository.findAll().stream()
                .filter(p -> !onlyActive || p.active())
                .filter(p -> isBlank(keyword)
                        || p.name().toLowerCase().contains(keyword.toLowerCase())
                        || p.sku().toLowerCase().contains(keyword.toLowerCase()))
                .filter(p -> isBlank(category)
                        || p.category().equalsIgnoreCase(category.trim()))
                .map(ProductResponse::from)
                .toList();
    }

    /**
     * Adjust stock by delta (+10 restock, -1 sold). Stock can reach zero
     * (out of stock) but never below: selling what we do not have is a bug
     * this guard makes impossible.
     */
    public ProductResponse adjustStock(long id, int delta) {
        Product product = findOrThrow(id);
        int newStock = product.stockQuantity() + delta;
        if (newStock < 0) {
            throw new IllegalStateException("Insufficient stock for product " + id
                    + ": have " + product.stockQuantity() + ", delta " + delta);
        }
        return ProductResponse.from(repository.save(product.withStock(newStock)));
    }

    public ProductResponse deactivate(long id) {
        Product product = findOrThrow(id);
        if (!product.active()) {
            throw new IllegalStateException("Product " + id + " is already inactive");
        }
        return ProductResponse.from(repository.save(product.deactivated()));
    }

    private Product findOrThrow(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Product " + id + " not found"));
    }

    private static Money parsePrice(String amount, String currency) {
        requireText(amount, "priceAmount");
        requireText(currency, "currency");
        Money price;
        try {
            price = Money.of(amount.trim(), currency.trim().toUpperCase());
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(
                    "Invalid priceAmount or currency: " + amount + " " + currency);
        }
        if (price.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("price must be greater than zero");
        }
        return price;
    }

    private static void requireText(String value, String field) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(field + " is required");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
