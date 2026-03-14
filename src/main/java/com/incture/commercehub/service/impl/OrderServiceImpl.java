package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.request.OrderRequest;
import com.incture.commercehub.dto.response.OrderItemResponse;
import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.entity.*;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.CartItemRepository;
import com.incture.commercehub.repository.CartRepository;
import com.incture.commercehub.repository.OrderRepository;
import com.incture.commercehub.repository.ProductRepository;
import com.incture.commercehub.repository.UserRepository;
import com.incture.commercehub.service.EmailService;
import com.incture.commercehub.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CartRepository cartRepository;

	@Autowired
	private CartItemRepository cartItemRepository;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private EmailService emailService;

	// ✅ Checkout
	@Override
	@Transactional
	public OrderResponse checkout(Long userId, OrderRequest request) {
		log.info("Processing checkout for userId: {}", userId);

		User user = userRepository.findById(userId).orElseThrow(() -> {
			log.error("User not found with id: {}", userId);
			return new ResourceNotFoundException("User not found with id: " + userId);
		});

		Cart cart = cartRepository.findByUserId(userId).orElseThrow(() -> {
			log.error("Cart not found for userId: {}", userId);
			return new ResourceNotFoundException("Cart not found for user: " + userId);
		});

		List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

		if (cartItems.isEmpty()) {
			log.warn("Checkout failed - Cart is empty for userId: {}", userId);
			throw new ResourceNotFoundException("Cart is empty. Add items before checkout.");
		}

		log.info("Cart has {} item(s) for userId: {}", cartItems.size(), userId);

		Order order = new Order();
		order.setUser(user);
		order.setTotalAmount(cart.getTotalPrice());
		order.setPaymentMode(request.getPaymentMode());
		order.setPaymentStatus(PaymentStatus.PENDING);
		order.setOrderStatus(OrderStatus.PLACED);
		order.setOrderItems(new ArrayList<>());

		Order savedOrder = orderRepository.save(order);

		for (CartItem cartItem : cartItems) {

			Product product = cartItem.getProduct();

			if (product.getStock() < cartItem.getQuantity()) {
				log.warn("Insufficient stock for product: {} | Available: {} | Requested: {}", product.getName(),
						product.getStock(), cartItem.getQuantity());
				throw new ResourceNotFoundException("Insufficient stock for: " + product.getName());
			}

			product.setStock(product.getStock() - cartItem.getQuantity());
			productRepository.save(product);
			log.debug("Stock updated for productId: {} | Remaining stock: {}", product.getId(), product.getStock());

			OrderItem orderItem = new OrderItem();
			orderItem.setOrder(savedOrder);
			orderItem.setProduct(product);
			orderItem.setQuantity(cartItem.getQuantity());
			orderItem.setPrice(product.getPrice());
			savedOrder.getOrderItems().add(orderItem);
		}

		orderRepository.save(savedOrder);

		// ✅ Clear cart
		cartItemRepository.deleteByCartId(cart.getId());
		cartRepository.updateTotalPrice(cart.getId(), 0.0);
		log.info("Cart cleared for userId: {}", userId);

		// ✅ Send email confirmation
		emailService.sendOrderConfirmation(user.getEmail(), savedOrder.getId(), savedOrder.getTotalAmount());
		log.info("Order confirmation email sent to: {}", user.getEmail());

		log.info("Checkout successful - orderId: {} | totalAmount: {}", savedOrder.getId(),
				savedOrder.getTotalAmount());
		return mapToOrderResponse(savedOrder);
	}

	// ✅ Get Order By ID
	@Override
	public OrderResponse getOrderById(Long id) {
		log.info("Fetching order with id: {}", id);

		Order order = orderRepository.findById(id).orElseThrow(() -> {
			log.error("Order not found with id: {}", id);
			return new ResourceNotFoundException("Order not found with id: " + id);
		});

		log.info("Order fetched successfully with id: {}", id);
		return mapToOrderResponse(order);
	}

	// ✅ Get Orders By User
	@Override
	public List<OrderResponse> getOrdersByUser(Long userId) {
		log.info("Fetching all orders for userId: {}", userId);

		List<OrderResponse> orders = orderRepository.findByUserId(userId).stream().map(this::mapToOrderResponse)
				.collect(Collectors.toList());

		log.info("Total orders found for userId {}: {}", userId, orders.size());
		return orders;
	}

	// ✅ Get All Orders
	@Override
	public List<OrderResponse> getAllOrders() {
		log.info("Fetching all orders");

		List<OrderResponse> orders = orderRepository.findAll().stream().map(this::mapToOrderResponse)
				.collect(Collectors.toList());

		log.info("Total orders fetched: {}", orders.size());
		return orders;
	}

	// ✅ Update Order Status
	@Override
	public OrderResponse updateOrderStatus(Long id, OrderStatus status) {
		log.info("Updating status for orderId: {} to: {}", id, status);

		Order order = orderRepository.findById(id).orElseThrow(() -> {
			log.error("Order not found with id: {}", id);
			return new ResourceNotFoundException("Order not found with id: " + id);
		});

		order.setOrderStatus(status);
		Order updatedOrder = orderRepository.save(order);
		log.info("Order status updated successfully for orderId: {} | New status: {}", id, status);
		return mapToOrderResponse(updatedOrder);
	}

	// ✅ Helper — Map Order to OrderResponse
	private OrderResponse mapToOrderResponse(Order order) {

		List<OrderItemResponse> itemResponses = order.getOrderItems().stream().map(this::mapToOrderItemResponse)
				.collect(Collectors.toList());

		OrderResponse response = new OrderResponse();
		response.setId(order.getId());
		response.setUserId(order.getUser().getId());
		response.setOrderItems(itemResponses);
		response.setTotalAmount(order.getTotalAmount());
		response.setOrderDate(order.getOrderDate());
		response.setPaymentMode(order.getPaymentMode());
		response.setPaymentStatus(order.getPaymentStatus());
		response.setOrderStatus(order.getOrderStatus());
		return response;
	}

	// ✅ Helper — Map OrderItem to OrderItemResponse
	private OrderItemResponse mapToOrderItemResponse(OrderItem item) {

		OrderItemResponse response = new OrderItemResponse();
		response.setId(item.getId());
		response.setProductId(item.getProduct().getId());
		response.setProductName(item.getProduct().getName());
		response.setQuantity(item.getQuantity());
		response.setPrice(item.getPrice());
		return response;
	}
}