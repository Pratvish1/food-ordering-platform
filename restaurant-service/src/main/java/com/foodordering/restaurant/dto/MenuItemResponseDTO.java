package com.foodordering.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemResponseDTO {
    private Long id;
    private String name;
    private String description;
    private Double price;
    private String category;
    private boolean available;
    private Long restaurantId;
}
