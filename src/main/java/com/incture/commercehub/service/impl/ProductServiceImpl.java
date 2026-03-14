package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.request.ProductRequest;
import com.incture.commercehub.dto.response.ProductResponse;
import com.incture.commercehub.entity.Product;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.ProductRepository;
import com.incture.commercehub.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
	private ProductRepository productRepository;

	// ✅ Add Product
	@Override
	public ProductResponse addProduct(ProductRequest request) {
		log.info("Adding new product with name: {}", request.getName());

		Product product = new Product();
		product.setName(request.getName());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setStock(request.getStock());
		product.setCategory(request.getCategory());
		product.setImageUrl(request.getImageUrl());
		product.setRating(request.getRating());

		Product savedProduct = productRepository.save(product);
		log.info("Product added successfully with id: {}", savedProduct.getId());
		return mapToProductResponse(savedProduct);
	}

	// ✅ Get All Products
	@Override
	public Page<ProductResponse> getAllProducts(Pageable pageable) {
		log.info("Fetching all products - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

		Page<ProductResponse> products = productRepository.findAll(pageable).map(this::mapToProductResponse);

		log.info("Total products fetched: {}", products.getTotalElements());
		return products;
	}

	// ✅ Get Product By ID
	@Override
	public ProductResponse getProductById(Long id) {
		log.info("Fetching product with id: {}", id);

		Product product = productRepository.findById(id).orElseThrow(() -> {
			log.error("Product not found with id: {}", id);
			return new ResourceNotFoundException("Product not found with id: " + id);
		});

		log.info("Product fetched successfully with id: {}", id);
		return mapToProductResponse(product);
	}

	// ✅ Get Products By Category
	@Override
	public Page<ProductResponse> getProductsByCategory(String category, Pageable pageable) {
		log.info("Fetching products by category: {}", category);

		Page<ProductResponse> products = productRepository.findByCategory(category, pageable)
				.map(this::mapToProductResponse);

		log.info("Total products found in category '{}': {}", category, products.getTotalElements());
		return products;
	}

	// ✅ Get Products By Price Range
	@Override
	public Page<ProductResponse> getProductsByPriceRange(Double minPrice, Double maxPrice, Pageable pageable) {
		log.info("Fetching products with price between {} and {}", minPrice, maxPrice);

		Page<ProductResponse> products = productRepository.findByPriceBetween(minPrice, maxPrice, pageable)
				.map(this::mapToProductResponse);

		log.info("Total products found in price range: {}", products.getTotalElements());
		return products;
	}

	// ✅ Update Product
	@Override
	public ProductResponse updateProduct(Long id, ProductRequest request) {
		log.info("Updating product with id: {}", id);

		Product product = productRepository.findById(id).orElseThrow(() -> {
			log.error("Product not found with id: {}", id);
			return new ResourceNotFoundException("Product not found with id: " + id);
		});

		product.setName(request.getName());
		product.setDescription(request.getDescription());
		product.setPrice(request.getPrice());
		product.setStock(request.getStock());
		product.setCategory(request.getCategory());
		product.setImageUrl(request.getImageUrl());
		product.setRating(request.getRating());

		Product updatedProduct = productRepository.save(product);
		log.info("Product updated successfully with id: {}", id);
		return mapToProductResponse(updatedProduct);
	}

	// ✅ Delete Product
	@Override
	public void deleteProduct(Long id) {
		log.info("Deleting product with id: {}", id);

		Product product = productRepository.findById(id).orElseThrow(() -> {
			log.error("Product not found with id: {}", id);
			return new ResourceNotFoundException("Product not found with id: " + id);
		});

		productRepository.delete(product);
		log.info("Product deleted successfully with id: {}", id);
	}

	// ✅ Helper — Map Product to ProductResponse
	private ProductResponse mapToProductResponse(Product product) {
		ProductResponse response = new ProductResponse();
		response.setId(product.getId());
		response.setName(product.getName());
		response.setDescription(product.getDescription());
		response.setPrice(product.getPrice());
		response.setStock(product.getStock());
		response.setCategory(product.getCategory());
		response.setImageUrl(product.getImageUrl());
		response.setRating(product.getRating());
		return response;
	}
}