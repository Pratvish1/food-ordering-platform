package com.foodordering.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponseDTO {
    private Long id;
    private Long menuItemId;
    private String itemName;
    private Double unitPrice;
    private Integer quantity;
    private Double subtotal;
}
