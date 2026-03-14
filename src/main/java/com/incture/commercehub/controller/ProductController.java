package com.incture.commercehub.controller;

import com.incture.commercehub.dto.request.ProductRequest;
import com.incture.commercehub.dto.response.ProductResponse;
import com.incture.commercehub.service.ProductService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Product APIs", description = "Product management and listing")
public class ProductController {

	@Autowired
	private ProductService productService;

	// ✅ POST /api/products — ADMIN
	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ProductResponse> addProduct(@Valid @RequestBody ProductRequest request) {
		ProductResponse response = productService.addProduct(request);
		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// ✅ GET /api/products — PUBLIC
	// Supports:
	// ?page=0&size=10&sortBy=price
	// ?category=Electronics
	// ?min=100&max=5000
	@GetMapping
	public ResponseEntity<Page<ProductResponse>> getAllProducts(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(required = false) String category, @RequestParam(required = false) Double min,
			@RequestParam(required = false) Double max) {

		Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));

		// Filter by category
		if (category != null && !category.isEmpty()) {
			return new ResponseEntity<>(productService.getProductsByCategory(category, pageable), HttpStatus.OK);
		}

		// Filter by price range
		if (min != null && max != null) {
			return new ResponseEntity<>(productService.getProductsByPriceRange(min, max, pageable), HttpStatus.OK);
		}

		// Get all products
		return new ResponseEntity<>(productService.getAllProducts(pageable), HttpStatus.OK);
	}

	// ✅ GET /api/products/{id} — PUBLIC
	@GetMapping("/{id}")
	public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
		ProductResponse response = productService.getProductById(id);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// ✅ PUT /api/products/{id} — ADMIN
	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ProductResponse> updateProduct(@PathVariable Long id,
			@Valid @RequestBody ProductRequest request) {
		ProductResponse response = productService.updateProduct(id, request);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// ✅ DELETE /api/products/{id} — ADMIN
	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
		productService.deleteProduct(id);
		return new ResponseEntity<>("Product deleted successfully", HttpStatus.OK);
	}
}
