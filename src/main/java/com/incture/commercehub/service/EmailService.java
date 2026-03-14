package com.incture.commercehub.service;

public interface EmailService {

	void sendOrderConfirmation(String email, Long orderId, Double totalAmount);
}