package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.entity.Order;
import com.incture.commercehub.entity.OrderStatus;
import com.incture.commercehub.entity.PaymentStatus;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.OrderRepository;
import com.incture.commercehub.service.OrderService;
import com.incture.commercehub.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PaymentServiceImpl implements PaymentService {

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private OrderService orderService;

	// ✅ Process Payment (Simulation)
	@Override
	public OrderResponse processPayment(Long orderId, String paymentMode) {

		// Get order
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

		// Simulate payment success or failure
		boolean paymentSuccess = simulatePayment();

		if (paymentSuccess) {
			// Payment SUCCESS
			order.setPaymentStatus(PaymentStatus.SUCCESS);
			order.setOrderStatus(OrderStatus.PLACED);
		} else {
			// Payment FAILED
			order.setPaymentStatus(PaymentStatus.FAILED);
			order.setOrderStatus(OrderStatus.CANCELLED);
		}

		// Save updated order
		orderRepository.save(order);

		return orderService.getOrderById(orderId);
	}

	// ✅ Simulate Payment
	// 80% success rate, 20% failure rate
	private boolean simulatePayment() {
		Random random = new Random();
		int result = random.nextInt(10);
		return result < 8;
	}
}
