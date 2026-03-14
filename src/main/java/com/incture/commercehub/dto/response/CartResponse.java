package com.incture.commercehub.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class CartResponse {

    private Long id;
    private Long userId;
    private List<CartItemResponse> items;
    private Double totalPrice;
}
