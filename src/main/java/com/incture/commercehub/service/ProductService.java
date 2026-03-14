package com.incture.commercehub.service;

import com.incture.commercehub.dto.request.ProductRequest;
import com.incture.commercehub.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    // Add product (Admin)
    ProductResponse addProduct(ProductRequest request);

    // Get all products with pagination
    Page<ProductResponse> getAllProducts(Pageable pageable);

    // Get product by ID
    ProductResponse getProductById(Long id);

    // Get products by category
    Page<ProductResponse> getProductsByCategory(
            String category, Pageable pageable);

    // Get products by price range
    Page<ProductResponse> getProductsByPriceRange(
            Double minPrice, Double maxPrice, Pageable pageable);

    // Update product (Admin)
    ProductResponse updateProduct(Long id, ProductRequest request);

    // Delete product (Admin)
    void deleteProduct(Long id);
}