package com.incture.commercehub.service.impl;

import com.incture.commercehub.dto.request.OrderRequest;
import com.incture.commercehub.dto.response.OrderItemResponse;
import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.entity.*;
import com.incture.commercehub.exception.InsufficientStockException;
import com.incture.commercehub.exception.ResourceNotFoundException;
import com.incture.commercehub.repository.CartItemRepository;
import com.incture.commercehub.repository.CartRepository;
import com.incture.commercehub.repository.OrderRepository;
import com.incture.commercehub.repository.ProductRepository;
import com.incture.commercehub.repository.UserRepository;
import com.incture.commercehub.service.EmailService;
import com.incture.commercehub.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

	@Autowired
	private ModelMapper modelMapper; // ← ADDED

	// Checkout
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
				log.warn("Insufficient stock for product: {} | " + "Available: {} | Requested: {}", product.getName(),
						product.getStock(), cartItem.getQuantity());
				throw new InsufficientStockException("Insufficient stock for: " + product.getName());
			}

			product.setStock(product.getStock() - cartItem.getQuantity());
			productRepository.save(product);
			log.debug("Stock updated for productId: {} | Remaining: {}", product.getId(), product.getStock());

			OrderItem orderItem = new OrderItem();
			orderItem.setOrder(savedOrder);
			orderItem.setProduct(product);
			orderItem.setQuantity(cartItem.getQuantity());
			orderItem.setPrice(product.getPrice());
			savedOrder.getOrderItems().add(orderItem);
		}

		orderRepository.save(savedOrder);

		// Clear cart
		cartItemRepository.deleteByCartId(cart.getId());
		cartRepository.updateTotalPrice(cart.getId(), 0.0);
		log.info("Cart cleared for userId: {}", userId);

		// Send email confirmation
		emailService.sendOrderConfirmation(user.getEmail(), savedOrder.getId(), savedOrder.getTotalAmount());
		log.info("Order confirmation email sent to: {}", user.getEmail());

		log.info("Checkout successful - orderId: {} | totalAmount: {}", savedOrder.getId(),
				savedOrder.getTotalAmount());
		return mapToOrderResponse(savedOrder);
	}

	// Get Order By ID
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

	// Get Orders By User
	@Override
	public List<OrderResponse> getOrdersByUser(Long userId) {
		log.info("Fetching all orders for userId: {}", userId);

		List<OrderResponse> orders = orderRepository.findByUserId(userId).stream().map(this::mapToOrderResponse)
				.collect(Collectors.toList());

		log.info("Total orders found for userId {}: {}", userId, orders.size());
		return orders;
	}

	// Get All Orders — PAGINATED
	@Override
	public Page<OrderResponse> getAllOrders(Pageable pageable) {
		log.info("Fetching all orders - page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

		Page<OrderResponse> orders = orderRepository.findAll(pageable).map(this::mapToOrderResponse);

		log.info("Total orders fetched: {}", orders.getTotalElements());
		return orders;
	}

	// Update Order Status
	@Override
	@Transactional
	public OrderResponse updateOrderStatus(Long id, OrderStatus status) {
		log.info("Updating status for orderId: {} to: {}", id, status);

		Order order = orderRepository.findById(id).orElseThrow(() -> {
			log.error("Order not found with id: {}", id);
			return new ResourceNotFoundException("Order not found with id: " + id);
		});

		// Restore stock if order is being CANCELLED
		if (status == OrderStatus.CANCELLED && order.getOrderStatus() != OrderStatus.CANCELLED
				&& order.getOrderStatus() != OrderStatus.DELIVERED) {

			log.info("Cancellation detected — restoring stock for orderId: {}", id);

			for (OrderItem item : order.getOrderItems()) {
				Product product = item.getProduct();
				int restoredStock = product.getStock() + item.getQuantity();
				product.setStock(restoredStock);
				productRepository.save(product);
				log.info("Stock restored for productId: {} | " + "Restored: {} | New stock: {}", product.getId(),
						item.getQuantity(), restoredStock);
			}
		}

		order.setOrderStatus(status);
		Order updatedOrder = orderRepository.save(order);
		log.info("Order status updated for orderId: {} | New status: {}", id, status);
		return mapToOrderResponse(updatedOrder);
	}

	// Helper — Map Order to OrderResponse
	private OrderResponse mapToOrderResponse(Order order) {

		OrderResponse response = modelMapper.map(order, OrderResponse.class);
		response.setUserId(order.getUser().getId());

		List<OrderItemResponse> itemResponses = order.getOrderItems().stream().map(item -> {
			OrderItemResponse r = modelMapper.map(item, OrderItemResponse.class);
			r.setProductId(item.getProduct().getId());
			r.setProductName(item.getProduct().getName());
			return r;
		}).collect(Collectors.toList());

		response.setOrderItems(itemResponses);
		return response;
	}
}