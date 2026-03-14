package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.response.CartItemResponse;
import com.incture.commercehub.dto.response.CartResponse;
import com.incture.commercehub.entity.Cart;
import com.incture.commercehub.entity.CartItem;
import com.incture.commercehub.entity.Product;
import com.incture.commercehub.entity.User;
import com.incture.commercehub.exception.InsufficientStockException;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.CartItemRepository;
import com.incture.commercehub.repository.CartRepository;
import com.incture.commercehub.repository.ProductRepository;
import com.incture.commercehub.repository.UserRepository;
import com.incture.commercehub.service.CartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CartServiceImpl implements CartService {

	@Autowired
	private CartRepository cartRepository;

	@Autowired
	private CartItemRepository cartItemRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private UserRepository userRepository;

	// ✅ Add To Cart
	@Override
	@Transactional
	public CartResponse addToCart(Long userId, Long productId, Integer quantity) {
		log.info("Adding productId: {} to cart for userId: {} | quantity: {}", productId, userId, quantity);

		User user = userRepository.findById(userId).orElseThrow(() -> {
			log.error("User not found with id: {}", userId);
			return new ResourceNotFoundException("User not found with id: " + userId);
		});

		Product product = productRepository.findById(productId).orElseThrow(() -> {
			log.error("Product not found with id: {}", productId);
			return new ResourceNotFoundException("Product not found with id: " + productId);
		});

		if (product.getStock() < quantity) {
			log.warn("Insufficient stock for productId: {} | Available: {} | Requested: {}", productId,
					product.getStock(), quantity);
			throw new InsufficientStockException("Insufficient stock for: " + product.getName());
		}

		Cart cart = cartRepository.findByUserId(userId).orElseGet(() -> {
			log.info("No cart found for userId: {} — creating new cart", userId);
			Cart newCart = new Cart();
			newCart.setUser(user);
			newCart.setTotalPrice(0.0);
			return cartRepository.save(newCart);
		});

		Optional<CartItem> existingItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

		if (existingItem.isPresent()) {
			CartItem cartItem = existingItem.get();
			cartItem.setQuantity(cartItem.getQuantity() + quantity);
			cartItemRepository.save(cartItem);
			log.info("Updated quantity for productId: {} in cart | New quantity: {}", productId,
					cartItem.getQuantity());
		} else {
			CartItem cartItem = new CartItem();
			cartItem.setCart(cart);
			cartItem.setProduct(product);
			cartItem.setQuantity(quantity);
			cartItemRepository.save(cartItem);
			log.info("New item added to cart - productId: {} for userId: {}", productId, userId);
		}

		return mapToCartResponse(cart.getId());
	}

	// ✅ Update Cart
	@Override
	@Transactional
	public CartResponse updateCart(Long userId, Long productId, Integer quantity) {
		log.info("Updating cart for userId: {} | productId: {} | new quantity: {}", userId, productId, quantity);

		Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> {
			log.error("Cart not found for userId: {}", userId);
			return new ResourceNotFoundException("Cart not found for user: " + userId);
		});

		CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).orElseThrow(() -> {
			log.error("Product id: {} not found in cart for userId: {}", productId, userId);
			return new ResourceNotFoundException("Product not found in cart");
		});

		Product product = cartItem.getProduct();
		if (product.getStock() < quantity) {
			log.warn("Insufficient stock for productId: {} | Available: {} | Requested: {}", productId,
					product.getStock(), quantity);
			throw new InsufficientStockException("Insufficient stock for: " + product.getName());
		}

		cartItem.setQuantity(quantity);
		cartItemRepository.save(cartItem);
		log.info("Cart item updated successfully for userId: {} | productId: {}", userId, productId);

		return mapToCartResponse(cart.getId());
	}

	// ✅ Remove From Cart
	@Override
	@Transactional
	public CartResponse removeFromCart(Long userId, Long productId) {
		log.info("Removing productId: {} from cart for userId: {}", productId, userId);

		Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> {
			log.error("Cart not found for userId: {}", userId);
			return new ResourceNotFoundException("Cart not found for user: " + userId);
		});

		CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId).orElseThrow(() -> {
			log.error("Product id: {} not found in cart for userId: {}", productId, userId);
			return new ResourceNotFoundException("Product not found in cart");
		});

		cartItemRepository.delete(cartItem);
		log.info("Product removed from cart successfully - productId: {} for userId: {}", productId, userId);

		return mapToCartResponse(cart.getId());
	}

	// ✅ Get Cart By User
	@Override
	@Transactional
	public CartResponse getCartByUser(Long userId) {
		log.info("Fetching cart for userId: {}", userId);

		Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> {
			log.error("Cart not found for userId: {}", userId);
			return new ResourceNotFoundException("Cart not found for user: " + userId);
		});

		log.info("Cart fetched successfully for userId: {}", userId);
		return mapToCartResponse(cart.getId());
	}

	// ✅ Clear Cart
	@Override
	@Transactional
	public void clearCart(Long userId) {
		log.info("Clearing cart for userId: {}", userId);

		Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> {
			log.error("Cart not found for userId: {}", userId);
			return new ResourceNotFoundException("Cart not found for user: " + userId);
		});

		cartItemRepository.deleteByCartId(cart.getId());
		cart.setTotalPrice(0.0);
		cartRepository.save(cart);
		log.info("Cart cleared successfully for userId: {}", userId);
	}

	// ✅ Helper — Map Cart to CartResponse
	private CartResponse mapToCartResponse(Long cartId) {

		Cart cart = cartRepository.findById(cartId).orElseThrow(() -> {
			log.error("Cart not found with id: {}", cartId);
			return new ResourceNotFoundException("Cart not found");
		});

		List<CartItem> items = cartItemRepository.findByCartId(cartId);

		double total = items.stream().mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity()).sum();

		cart.setTotalPrice(total);
		cartRepository.save(cart);
		log.debug("Cart total calculated: {} for cartId: {}", total, cartId);

		List<CartItemResponse> itemResponses = items.stream().map(this::mapToCartItemResponse)
				.collect(Collectors.toList());

		CartResponse response = new CartResponse();
		response.setId(cart.getId());
		response.setUserId(cart.getUser().getId());
		response.setItems(itemResponses);
		response.setTotalPrice(total);
		return response;
	}

	// ✅ Helper — Map CartItem to CartItemResponse
	private CartItemResponse mapToCartItemResponse(CartItem item) {
		CartItemResponse response = new CartItemResponse();
		response.setId(item.getId());
		response.setProductId(item.getProduct().getId());
		response.setProductName(item.getProduct().getName());
		response.setProductPrice(item.getProduct().getPrice());
		response.setQuantity(item.getQuantity());
		response.setTotalItemPrice(item.getProduct().getPrice() * item.getQuantity());
		return response;
	}
}