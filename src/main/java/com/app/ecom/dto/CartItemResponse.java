package com.app.ecom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemResponse
{
    private Long userId;
    private ItemDto item;
    private Integer quantity;
    private BigDecimal price;
}
