package com.foodordering.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponseDTO {
    private Long id;
    private String name;
    private String cuisineType;
    private String address;
    private String phoneNumber;
    private boolean isOpen;
    private List<MenuItemResponseDTO> menuItems;
}
