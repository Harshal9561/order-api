package com.harshal_it.dto;

import com.harshal_it.entity.OrderEntity;
import lombok.Data;

@Data
public class OrderItemDto {
    private Integer itemId;
    private String imageUrl;
    private Integer quantity;
    private Double unitPrice;
    private String productName;
    private OrderEntity order;

}
