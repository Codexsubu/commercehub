package com.incture.commercehub.dto.response;

import com.incture.commercehub.entity.OrderStatus;
import com.incture.commercehub.entity.PaymentStatus;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {

    private Long id;
    private Long userId;
    private List<OrderItemResponse> orderItems;
    private Double totalAmount;
    private LocalDateTime orderDate;
    private String paymentMode;
    private PaymentStatus paymentStatus;
    private OrderStatus orderStatus;
}