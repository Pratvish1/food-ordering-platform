package com.foodordering.restaurant.controller;

import com.foodordering.restaurant.dto.ApiResponse;
import com.foodordering.restaurant.dto.MenuItemRequestDTO;
import com.foodordering.restaurant.dto.MenuItemResponseDTO;
import com.foodordering.restaurant.service.MenuItemService;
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
@Tag(name = "Menu Management", description = "CRUD APIs for managing restaurant menus")
public class MenuItemController {

    private final MenuItemService menuItemService;

    @PostMapping("/{restaurantId}/menu")
    @Operation(summary = "Add a menu item to restaurant")
    public ResponseEntity<ApiResponse<MenuItemResponseDTO>> addMenuItem(
            @PathVariable Long restaurantId,
            @Valid @RequestBody MenuItemRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<MenuItemResponseDTO>builder()
                        .success(true)
                        .message("Menu item added successfully")
                        .data(menuItemService.addMenuItem(restaurantId, dto))
                        .build());
    }

    @GetMapping("/{restaurantId}/menu")
    @Operation(summary = "Get all menu items of a restaurant")
    public ResponseEntity<ApiResponse<List<MenuItemResponseDTO>>> getMenu(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(ApiResponse.<List<MenuItemResponseDTO>>builder()
                .success(true)
                .message("Menu fetched successfully")
                .data(menuItemService.getMenuByRestaurant(restaurantId))
                .build());
    }

    // used internally by order service via Eureka to validate items
    @GetMapping("/menu/{itemId}")
    @Operation(summary = "Get a menu item by ID")
    public ResponseEntity<ApiResponse<MenuItemResponseDTO>> getMenuItemById(@PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.<MenuItemResponseDTO>builder()
                .success(true)
                .message("Menu item fetched successfully")
                .data(menuItemService.getMenuItemById(itemId))
                .build());
    }
}
