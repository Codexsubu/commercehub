package com.incture.commercehub.controller;

import com.incture.commercehub.dto.request.OrderRequest;
import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.entity.OrderStatus;
import com.incture.commercehub.entity.User;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.UserRepository;
import com.incture.commercehub.service.OrderService;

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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Order APIs", description = "Order placement and management")
public class OrderController {

	@Autowired
	private OrderService orderService;

	@Autowired
	private UserRepository userRepository;

	// Get current user ID from JWT token
	private Long getCurrentUserId() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String email = auth.getName();
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return user.getId();
	}

	// POST /api/orders/checkout
	@PostMapping("/checkout")
	public ResponseEntity<OrderResponse> checkout(@Valid @RequestBody OrderRequest request) {

		Long userId = getCurrentUserId();
		OrderResponse response = orderService.checkout(userId, request);
		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// GET /api/orders/{id}
	@GetMapping("/{id}")
	public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {

		OrderResponse response = orderService.getOrderById(id);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// GET /api/orders
	@GetMapping
	public ResponseEntity<List<OrderResponse>> getOrdersByUser() {

		Long userId = getCurrentUserId();
		List<OrderResponse> response = orderService.getOrdersByUser(userId);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// GET /api/orders/all — ADMIN ONLY — PAGINATED 
	@GetMapping("/all")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Page<OrderResponse>> getAllOrders(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {

		Pageable pageable = PageRequest.of(page, size, Sort.by("orderDate").descending());

		Page<OrderResponse> response = orderService.getAllOrders(pageable);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// PUT /api/orders/{id}/status — ADMIN ONLY
	@PutMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {

		OrderResponse response = orderService.updateOrderStatus(id, status);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
}