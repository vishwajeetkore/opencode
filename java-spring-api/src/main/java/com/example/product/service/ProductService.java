package com.example.product.service;

import com.example.product.dto.ProductRequest;
import com.example.product.exception.ProductNotFoundException;
import com.example.product.model.Product;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory product service — swap the map for a JPA repository when a
 * database is added.
 */
@Service
public class ProductService {

    private final Map<Long, Product> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Product> findAll(String nameFilter) {
        return store.values().stream()
                .filter(p -> nameFilter == null || nameFilter.isBlank()
                        || p.getName().toLowerCase().contains(nameFilter.toLowerCase()))
                .sorted(Comparator.comparing(Product::getId))
                .toList();
    }

    public Product findById(Long id) {
        Product product = store.get(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }

    public Product create(ProductRequest request) {
        long id = sequence.incrementAndGet();
        Product product = new Product(id, request.name(), request.description(), request.price());
        store.put(id, product);
        return product;
    }

    public Product update(Long id, ProductRequest request) {
        Product existing = findById(id);
        existing.setName(request.name());
        existing.setDescription(request.description());
        existing.setPrice(request.price());
        return existing;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new ProductNotFoundException(id);
        }
    }

    public long count() {
        return store.size();
    }
}
