package com.foodordering.order.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RestaurantDTO {
    private Long id;
    private String name;
    private String cuisineType;
    private String address;
    private String phoneNumber;
    private boolean isOpen;
}
