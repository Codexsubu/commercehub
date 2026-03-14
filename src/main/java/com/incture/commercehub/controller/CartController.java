package com.incture.commercehub.controller;

import com.incture.commercehub.dto.response.CartResponse;
import com.incture.commercehub.entity.User;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.UserRepository;
import com.incture.commercehub.service.CartService;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@Tag(name = "Cart APIs", description = "Shopping cart management")

public class CartController {

	@Autowired
	private CartService cartService;

	@Autowired
	private UserRepository userRepository;

	// ✅ Get current user ID from JWT token
	private Long getCurrentUserId() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		String email = auth.getName();
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return user.getId();
	}

	// ✅ POST /api/cart/add/{productId}?quantity=2
	@PostMapping("/add/{productId}")
	public ResponseEntity<CartResponse> addToCart(@PathVariable Long productId,
			@RequestParam(defaultValue = "1") Integer quantity) {

		Long userId = getCurrentUserId();
		CartResponse response = cartService.addToCart(userId, productId, quantity);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// ✅ PUT /api/cart/update/{productId}?quantity=3
	@PutMapping("/update/{productId}")
	public ResponseEntity<CartResponse> updateCart(@PathVariable Long productId, @RequestParam Integer quantity) {

		Long userId = getCurrentUserId();
		CartResponse response = cartService.updateCart(userId, productId, quantity);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// ✅ DELETE /api/cart/remove/{productId}
	@DeleteMapping("/remove/{productId}")
	public ResponseEntity<CartResponse> removeFromCart(@PathVariable Long productId) {

		Long userId = getCurrentUserId();
		CartResponse response = cartService.removeFromCart(userId, productId);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// ✅ GET /api/cart
	@GetMapping
	public ResponseEntity<CartResponse> getCart() {

		Long userId = getCurrentUserId();
		CartResponse response = cartService.getCartByUser(userId);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
}
