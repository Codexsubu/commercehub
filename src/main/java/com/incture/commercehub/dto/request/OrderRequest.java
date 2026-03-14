package com.incture.commercehub.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderRequest {

    @NotBlank(message = "Payment mode is required")
    private String paymentMode;
}