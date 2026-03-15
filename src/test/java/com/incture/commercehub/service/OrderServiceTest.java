package com.incture.commercehub.service;

import com.incture.commercehub.entity.*;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.*;
import com.incture.commercehub.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;
	@Mock
	private UserRepository userRepository;
	@Mock
	private CartRepository cartRepository;
	@Mock
	private CartItemRepository cartItemRepository;
	@Mock
	private ProductRepository productRepository;
	@Mock
	private EmailService emailService;

	@InjectMocks
	private OrderServiceImpl orderService;

	// Test — Get Order By ID Success
	@Test
	void testGetOrderById_Success() {
		Order order = new Order();
		order.setId(1L);
		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

		assertNotNull(orderService.getOrderById(1L));
	}

	// Test — Get Order By ID Not Found
	@Test
	void testGetOrderById_NotFound() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(99L));
	}

	// Test — Update Order Status
	@Test
	void testUpdateOrderStatus_Success() {
		Order order = new Order();
		order.setId(1L);
		order.setOrderStatus(OrderStatus.PLACED);
		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
		when(orderRepository.save(any())).thenReturn(order);

		assertNotNull(orderService.updateOrderStatus(1L, OrderStatus.SHIPPED));
		verify(orderRepository, times(1)).save(any());
	}
}