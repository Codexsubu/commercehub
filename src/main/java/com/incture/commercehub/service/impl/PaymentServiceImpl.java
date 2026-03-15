package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.entity.Order;
import com.incture.commercehub.entity.OrderItem;
import com.incture.commercehub.entity.OrderStatus;
import com.incture.commercehub.entity.PaymentStatus;
import com.incture.commercehub.entity.Product;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.OrderRepository;
import com.incture.commercehub.repository.ProductRepository;
import com.incture.commercehub.service.OrderService;
import com.incture.commercehub.service.PaymentService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private OrderService orderService;

	@Autowired
	private ProductRepository productRepository; //  for stock restoration

	// Process Payment (Simulation)
	@Override
	@Transactional
	public OrderResponse processPayment(Long orderId, String paymentMode) {

		log.info("Payment request received for orderId: {}" + " | paymentMode: {}", orderId, paymentMode);

		// Get order
		Order order = orderRepository.findById(orderId).orElseThrow(() -> {
			log.error("Order not found with id: {}", orderId);
			return new ResourceNotFoundException("Order not found with id: " + orderId);
		});

		// Simulate payment — 80% success, 20% failure
		boolean paymentSuccess = simulatePayment();

		if (paymentSuccess) {
			// Payment SUCCESS
			order.setPaymentStatus(PaymentStatus.SUCCESS);
			order.setOrderStatus(OrderStatus.PLACED);
			log.info("Payment SUCCESS for orderId: {}" + " | Status updated to PLACED", orderId);

		} else {
			// Payment FAILED — restore stock 
			order.setPaymentStatus(PaymentStatus.FAILED);
			order.setOrderStatus(OrderStatus.CANCELLED);
			log.warn("Payment FAILED for orderId: {}" + " | Order CANCELLED", orderId);

			for (OrderItem item : order.getOrderItems()) {
				Product product = item.getProduct();
				int restoredStock = product.getStock() + item.getQuantity();
				product.setStock(restoredStock);
				productRepository.save(product);
				log.warn("Stock restored after payment failure" + " — productId: {} | Restored: {} | New stock: {}",
						product.getId(), item.getQuantity(), restoredStock);
			}
		}

		// Save updated order
		orderRepository.save(order);
		log.info("Order status saved successfully for orderId: {}", orderId);

		return orderService.getOrderById(orderId);
	}

	// Simulate Payment — 80% success, 20% failure
	private boolean simulatePayment() {
		Random random = new Random();
		int result = random.nextInt(10);
		log.debug("Payment simulation result: {} (< 8 = success)", result);
		return result < 8;
	}
}