package com.incture.commercehub.service;

import com.incture.commercehub.dto.request.OrderRequest;
import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface OrderService {

	// Place order from cart
	OrderResponse checkout(Long userId, OrderRequest request);

	// Get order by ID
	OrderResponse getOrderById(Long id);

	// Get all orders by user
	List<OrderResponse> getOrdersByUser(Long userId);

	// Get all orders (Admin) — PAGINATED ← CHANGED
	Page<OrderResponse> getAllOrders(Pageable pageable);

	// Update order status (Admin)
	OrderResponse updateOrderStatus(Long id, OrderStatus status);
}