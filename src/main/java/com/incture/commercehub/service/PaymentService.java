package com.incture.commercehub.service;

import com.incture.commercehub.dto.response.OrderResponse;

public interface PaymentService {

    // Simulate payment
    OrderResponse processPayment(Long orderId, String paymentMode);
}