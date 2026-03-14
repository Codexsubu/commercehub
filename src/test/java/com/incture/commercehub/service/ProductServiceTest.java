package com.incture.commercehub.service;

import com.incture.commercehub.dto.request.ProductRequest;
import com.incture.commercehub.dto.response.ProductResponse;
import com.incture.commercehub.entity.Product;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.ProductRepository;
import com.incture.commercehub.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@InjectMocks
	private ProductServiceImpl productService;

	private Product product;
	private ProductRequest productRequest;
	private Pageable pageable;

	@BeforeEach
	void setUp() {

		// Setup test product
		product = new Product();
		product.setId(1L);
		product.setName("iPhone 15 Pro");
		product.setDescription("Latest Apple iPhone");
		product.setPrice(90000.0);
		product.setStock(100);
		product.setCategory("Electronics");
		product.setImageUrl("https://example.com/iphone.jpg");
		product.setRating(4.5);

		// Setup product request
		productRequest = new ProductRequest();
		productRequest.setName("iPhone 15 Pro");
		productRequest.setDescription("Latest Apple iPhone");
		productRequest.setPrice(90000.0);
		productRequest.setStock(100);
		productRequest.setCategory("Electronics");
		productRequest.setImageUrl("https://example.com/iphone.jpg");
		productRequest.setRating(4.5);

		// Setup pageable
		pageable = PageRequest.of(0, 10);
	}

	// ✅ Test 1 — Add Product Success
	@Test
	void testAddProduct_Success() {

		// Arrange
		when(productRepository.save(any(Product.class))).thenReturn(product);

		// Act
		ProductResponse response = productService.addProduct(productRequest);

		// Assert
		assertNotNull(response);
		assertEquals("iPhone 15 Pro", response.getName());
		assertEquals(90000.0, response.getPrice());
		assertEquals("Electronics", response.getCategory());
		verify(productRepository, times(1)).save(any(Product.class));
	}

	// ✅ Test 2 — Get All Products Success
	@Test
	void testGetAllProducts_Success() {

		// Arrange
		Product product2 = new Product();
		product2.setId(2L);
		product2.setName("Samsung Galaxy S24");
		product2.setPrice(65000.0);
		product2.setCategory("Electronics");
		product2.setStock(50);

		Page<Product> productPage = new PageImpl<>(Arrays.asList(product, product2));
		when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

		// Act
		Page<ProductResponse> responses = productService.getAllProducts(pageable);

		// Assert
		assertNotNull(responses);
		assertEquals(2, responses.getTotalElements());
		assertEquals("iPhone 15 Pro", responses.getContent().get(0).getName());
	}

	// ✅ Test 3 — Get Product By ID Success
	@Test
	void testGetProductById_Success() {

		// Arrange
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		// Act
		ProductResponse response = productService.getProductById(1L);

		// Assert
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("iPhone 15 Pro", response.getName());
		assertEquals(90000.0, response.getPrice());
	}

	// ✅ Test 4 — Get Product By ID Not Found
	@Test
	void testGetProductById_NotFound() {

		// Arrange
		when(productRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(99L));
	}

	// ✅ Test 5 — Get Products By Category
	@Test
	void testGetProductsByCategory_Success() {

		// Arrange
		Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
		when(productRepository.findByCategory(anyString(), any(Pageable.class))).thenReturn(productPage);

		// Act
		Page<ProductResponse> responses = productService.getProductsByCategory("Electronics", pageable);

		// Assert
		assertNotNull(responses);
		assertEquals(1, responses.getTotalElements());
		assertEquals("Electronics", responses.getContent().get(0).getCategory());
	}

	// ✅ Test 6 — Get Products By Price Range
	@Test
	void testGetProductsByPriceRange_Success() {

		// Arrange
		Page<Product> productPage = new PageImpl<>(Arrays.asList(product));
		when(productRepository.findByPriceBetween(anyDouble(), anyDouble(), any(Pageable.class)))
				.thenReturn(productPage);

		// Act
		Page<ProductResponse> responses = productService.getProductsByPriceRange(50000.0, 100000.0, pageable);

		// Assert
		assertNotNull(responses);
		assertEquals(1, responses.getTotalElements());
		assertEquals(90000.0, responses.getContent().get(0).getPrice());
	}

	// ✅ Test 7 — Update Product Success
	@Test
	void testUpdateProduct_Success() {

		// Arrange
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		when(productRepository.save(any(Product.class))).thenReturn(product);

		// Act
		ProductResponse response = productService.updateProduct(1L, productRequest);

		// Assert
		assertNotNull(response);
		assertEquals("iPhone 15 Pro", response.getName());
		verify(productRepository, times(1)).save(any(Product.class));
	}

	// ✅ Test 8 — Update Product Not Found
	@Test
	void testUpdateProduct_NotFound() {

		// Arrange
		when(productRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(99L, productRequest));

		verify(productRepository, never()).save(any(Product.class));
	}

	// ✅ Test 9 — Delete Product Success
	@Test
	void testDeleteProduct_Success() {

		// Arrange
		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		doNothing().when(productRepository).delete(any(Product.class));

		// Act
		productService.deleteProduct(1L);

		// Assert
		verify(productRepository, times(1)).delete(any(Product.class));
	}

	// ✅ Test 10 — Delete Product Not Found
	@Test
	void testDeleteProduct_NotFound() {

		// Arrange
		when(productRepository.findById(99L)).thenReturn(Optional.empty());

		// Act & Assert
		assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(99L));

		verify(productRepository, never()).delete(any(Product.class));
	}
}
