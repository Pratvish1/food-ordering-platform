package com.foodordering.order.controller;

import com.foodordering.order.dto.ApiResponse;
import com.foodordering.order.dto.OrderRequestDTO;
import com.foodordering.order.dto.OrderResponseDTO;
import com.foodordering.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order Management", description = "CRUD APIs for placing and managing food orders")
public class OrderController {

    private final OrderService orderService;

    // CREATE
    @PostMapping
    @Operation(summary = "Place a new order",
            description = "Validates restaurant is open and items are available via Restaurant Service through Eureka.")
    public ResponseEntity<ApiResponse<OrderResponseDTO>> placeOrder(@Valid @RequestBody OrderRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<OrderResponseDTO>builder()
                        .success(true)
                        .message("Order placed successfully")
                        .data(orderService.placeOrder(dto))
                        .build());
    }

    // READ ALL
    @GetMapping
    @Operation(summary = "Get all orders")
    public ResponseEntity<ApiResponse<List<OrderResponseDTO>>> getAllOrders() {
        return ResponseEntity.ok(ApiResponse.<List<OrderResponseDTO>>builder()
                .success(true)
                .message("All orders fetched successfully")
                .data(orderService.getAllOrders())
                .build());
    }

    // READ ONE
    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<ApiResponse<OrderResponseDTO>> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.<OrderResponseDTO>builder()
                .success(true)
                .message("Order fetched successfully")
                .data(orderService.getOrderById(id))
                .build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an order",
            description = "Only CANCELLED or DELIVERED orders can be deleted.")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Order deleted successfully")
                .build());
    }
}
