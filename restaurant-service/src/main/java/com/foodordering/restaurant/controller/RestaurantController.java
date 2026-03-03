package com.foodordering.restaurant.controller;

import com.foodordering.restaurant.dto.ApiResponse;
import com.foodordering.restaurant.dto.RestaurantRequestDTO;
import com.foodordering.restaurant.dto.RestaurantResponseDTO;
import com.foodordering.restaurant.service.RestaurantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
@Tag(name = "Restaurant Management", description = "CRUD APIs for managing restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    @PostMapping
    @Operation(summary = "Create a new restaurant")
    public ResponseEntity<ApiResponse<RestaurantResponseDTO>> createRestaurant(
            @Valid @RequestBody RestaurantRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<RestaurantResponseDTO>builder()
                        .success(true)
                        .message("Restaurant created successfully")
                        .data(restaurantService.createRestaurant(dto))
                        .build());
    }

    @GetMapping
    @Operation(summary = "Get all restaurants")
    public ResponseEntity<ApiResponse<List<RestaurantResponseDTO>>> getAllRestaurants() {
        return ResponseEntity.ok(ApiResponse.<List<RestaurantResponseDTO>>builder()
                .success(true)
                .message("Restaurants fetched successfully")
                .data(restaurantService.getAllRestaurants())
                .build());
    }

    // used internally by Order Service via Eureka
    @GetMapping("/{id}")
    @Operation(summary = "Get restaurant by ID")
    public ResponseEntity<ApiResponse<RestaurantResponseDTO>> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<RestaurantResponseDTO>builder()
                .success(true)
                .message("Restaurant fetched successfully")
                .data(restaurantService.getRestaurantById(id))
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update restaurant details")
    public ResponseEntity<ApiResponse<RestaurantResponseDTO>> updateRestaurant(
            @PathVariable Long id, @Valid @RequestBody RestaurantRequestDTO dto) {
        return ResponseEntity.ok(ApiResponse.<RestaurantResponseDTO>builder()
                .success(true)
                .message("Restaurant updated successfully")
                .data(restaurantService.updateRestaurant(id, dto))
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a restaurant")
    public ResponseEntity<ApiResponse<Void>> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Restaurant deleted successfully")
                .build());
    }
}
