package com.incture.commercehub.controller;

import com.incture.commercehub.dto.response.OrderResponse;
import com.incture.commercehub.service.PaymentService;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment APIs", description = "Payment processing simulation")
public class PaymentController {

	@Autowired
	private PaymentService paymentService;

	// ✅ POST /api/payments/{orderId}
	@PostMapping("/{orderId}")
	public ResponseEntity<OrderResponse> processPayment(@PathVariable Long orderId, @RequestParam String paymentMode) {

		OrderResponse response = paymentService.processPayment(orderId, paymentMode);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}
}