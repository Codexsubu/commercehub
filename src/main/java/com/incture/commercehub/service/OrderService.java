package com.incture.commercehub.service;

import com.incture.commercehub.dto.request.OrderRequest;
import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.entity.OrderStatus;
import java.util.List;

public interface OrderService {

    // Place order from cart
    OrderResponse checkout(Long userId, OrderRequest request);

    // Get order by ID
    OrderResponse getOrderById(Long id);

    // Get all orders by user
    List<OrderResponse> getOrdersByUser(Long userId);

    // Get all orders (Admin)
    List<OrderResponse> getAllOrders();

    // Update order status (Admin)
    OrderResponse updateOrderStatus(Long id, OrderStatus status);
}