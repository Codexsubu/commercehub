package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.request.ProductRequest;
import com.incture.commercehub.dto.response.ProductResponse;
import com.incture.commercehub.entity.Product;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.ProductRepository;
import com.incture.commercehub.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ModelMapper modelMapper;

	// Add Product
	@Override
	public ProductResponse addProduct(ProductRequest request) {
		log.info("Adding new product with name: {}", request.getName());

		Product product = modelMapper.map(request, Product.class);

		Product savedProduct = productRepository.save(product);
		log.info("Product added successfully with id: {}", savedProduct.getId());

		return modelMapper.map(savedProduct, ProductResponse.class);
	}

	// Get All Products
	@Override
	public Page<ProductResponse> getAllProducts(Pageable pageable) {
		log.info("Fetching all products - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

		Page<ProductResponse> products = productRepository.findAll(pageable)
				.map(product -> modelMapper.map(product, ProductResponse.class));

		log.info("Total products fetched: {}", products.getTotalElements());
		return products;
	}

	// Get Product By ID
	@Override
	public ProductResponse getProductById(Long id) {
		log.info("Fetching product with id: {}", id);

		Product product = productRepository.findById(id).orElseThrow(() -> {
			log.error("Product not found with id: {}", id);
			return new ResourceNotFoundException("Product not found with id: " + id);
		});

		log.info("Product fetched successfully with id: {}", id);
		return modelMapper.map(product, ProductResponse.class);
	}

	// Get Products By Category
	@Override
	public Page<ProductResponse> getProductsByCategory(String category, Pageable pageable) {
		log.info("Fetching products by category: {}", category);

		Page<ProductResponse> products = productRepository.findByCategory(category, pageable)
				.map(product -> modelMapper.map(product, ProductResponse.class));

		log.info("Total products found in category '{}': {}", category, products.getTotalElements());
		return products;
	}

	// Get Products By Price Range
	@Override
	public Page<ProductResponse> getProductsByPriceRange(Double minPrice, Double maxPrice, Pageable pageable) {
		log.info("Fetching products with price between {} and {}", minPrice, maxPrice);

		Page<ProductResponse> products = productRepository.findByPriceBetween(minPrice, maxPrice, pageable)
				.map(product -> modelMapper.map(product, ProductResponse.class));

		log.info("Total products found in price range: {}", products.getTotalElements());
		return products;
	}

	// Update Product
	@Override
	public ProductResponse updateProduct(Long id, ProductRequest request) {
		log.info("Updating product with id: {}", id);

		Product product = productRepository.findById(id).orElseThrow(() -> {
			log.error("Product not found with id: {}", id);
			return new ResourceNotFoundException("Product not found with id: " + id);
		});

		modelMapper.map(request, product);

		Product updatedProduct = productRepository.save(product);
		log.info("Product updated successfully with id: {}", id);
		return modelMapper.map(updatedProduct, ProductResponse.class);
	}

	// Delete Product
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
}