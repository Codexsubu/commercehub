package com.incture.commercehub.service;

import com.incture.commercehub.dto.response.CartResponse;

public interface CartService {

    // Add product to cart
    CartResponse addToCart(Long userId, Long productId, 
                           Integer quantity);

    // Update quantity in cart
    CartResponse updateCart(Long userId, Long productId, 
                            Integer quantity);

    // Remove product from cart
    CartResponse removeFromCart(Long userId, Long productId);

    // Get cart by user
    CartResponse getCartByUser(Long userId);

    // Clear cart after checkout
    void clearCart(Long userId);
}