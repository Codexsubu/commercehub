package com.incture.commercehub.service;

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
import com.incture.commercehub.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private User user;
    private Product product;
    private Cart cart;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {

        // Setup user
        user = new User();
        user.setId(1L);
        user.setName("John Doe");
        user.setEmail("john@gmail.com");

        // Setup product
        product = new Product();
        product.setId(1L);
        product.setName("iPhone 15 Pro");
        product.setPrice(90000.0);
        product.setStock(100);

        // Setup cart
        cart = new Cart();
        cart.setId(1L);
        cart.setUser(user);
        cart.setTotalPrice(0.0);

        // Setup cart item
        cartItem = new CartItem();
        cartItem.setId(1L);
        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(2);
    }

    // ✅ Test 1 — Add To Cart Success (New Cart)
    @Test
    void testAddToCart_NewCart_Success() {

        // Arrange
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class)))
                .thenReturn(cart);
        when(cartItemRepository
                .findByCartIdAndProductId(anyLong(), anyLong()))
                .thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class)))
                .thenReturn(cartItem);
        when(cartRepository.findById(anyLong()))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(anyLong()))
                .thenReturn(Arrays.asList(cartItem));

        // Act
        CartResponse response = cartService
                .addToCart(1L, 1L, 2);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        verify(cartItemRepository, times(1))
                .save(any(CartItem.class));
    }

    // ✅ Test 2 — Add To Cart Insufficient Stock
    @Test
    void testAddToCart_InsufficientStock() {

        // Arrange
        product.setStock(1); // Only 1 in stock
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        // Act & Assert
        assertThrows(InsufficientStockException.class, () ->
                cartService.addToCart(1L, 1L, 5)); // Request 5

        verify(cartItemRepository, never())
                .save(any(CartItem.class));
    }

    // ✅ Test 3 — Add To Cart User Not Found
    @Test
    void testAddToCart_UserNotFound() {

        // Arrange
        when(userRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                cartService.addToCart(99L, 1L, 2));
    }

    // ✅ Test 4 — Add To Cart Product Not Found
    @Test
    void testAddToCart_ProductNotFound() {

        // Arrange
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                cartService.addToCart(1L, 99L, 2));
    }

    // ✅ Test 5 — Update Cart Success
    @Test
    void testUpdateCart_Success() {

        // Arrange
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository
                .findByCartIdAndProductId(anyLong(), anyLong()))
                .thenReturn(Optional.of(cartItem));
        when(cartItemRepository.save(any(CartItem.class)))
                .thenReturn(cartItem);
        when(cartRepository.findById(anyLong()))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(anyLong()))
                .thenReturn(Arrays.asList(cartItem));

        // Act
        CartResponse response = cartService
                .updateCart(1L, 1L, 3);

        // Assert
        assertNotNull(response);
        verify(cartItemRepository, times(1))
                .save(any(CartItem.class));
    }

    // ✅ Test 6 — Update Cart Not Found
    @Test
    void testUpdateCart_CartNotFound() {

        // Arrange
        when(cartRepository.findByUserId(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                cartService.updateCart(99L, 1L, 3));
    }

    // ✅ Test 7 — Remove From Cart Success
    @Test
    void testRemoveFromCart_Success() {

        // Arrange
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository
                .findByCartIdAndProductId(anyLong(), anyLong()))
                .thenReturn(Optional.of(cartItem));
        doNothing().when(cartItemRepository)
                .delete(any(CartItem.class));
        when(cartRepository.findById(anyLong()))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(anyLong()))
                .thenReturn(Arrays.asList());

        // Act
        CartResponse response = cartService
                .removeFromCart(1L, 1L);

        // Assert
        assertNotNull(response);
        verify(cartItemRepository, times(1))
                .delete(any(CartItem.class));
    }

    // ✅ Test 8 — Remove From Cart Item Not Found
    @Test
    void testRemoveFromCart_ItemNotFound() {

        // Arrange
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository
                .findByCartIdAndProductId(anyLong(), anyLong()))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                cartService.removeFromCart(1L, 99L));

        verify(cartItemRepository, never())
                .delete(any(CartItem.class));
    }

    // ✅ Test 9 — Get Cart By User Success
    @Test
    void testGetCartByUser_Success() {

        // Arrange
        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));
        when(cartRepository.findById(anyLong()))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartId(anyLong()))
                .thenReturn(Arrays.asList(cartItem));

        // Act
        CartResponse response = cartService
                .getCartByUser(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getUserId());
    }

    // ✅ Test 10 — Get Cart By User Not Found
    @Test
    void testGetCartByUser_NotFound() {

        // Arrange
        when(cartRepository.findByUserId(99L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () ->
                cartService.getCartByUser(99L));
    }
}
