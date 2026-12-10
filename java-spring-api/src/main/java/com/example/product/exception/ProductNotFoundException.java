package com.example.product.exception;

/**
 * Thrown when a product cannot be found by id.
 */
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Product not found with id " + id);
    }
}
