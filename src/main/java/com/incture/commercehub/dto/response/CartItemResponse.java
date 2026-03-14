package com.incture.commercehub.dto.response;

import lombok.Data;

@Data
public class CartItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private Double productPrice;
    private Integer quantity;
    private Double totalItemPrice;
}
