package com.foodordering.order.service;

import com.foodordering.order.client.MenuItemDTO;
import com.foodordering.order.client.RestaurantDTO;
import com.foodordering.order.client.RestaurantServiceClient;
import com.foodordering.order.dto.OrderItemRequestDTO;
import com.foodordering.order.dto.OrderItemResponseDTO;
import com.foodordering.order.dto.OrderRequestDTO;
import com.foodordering.order.dto.OrderResponseDTO;
import com.foodordering.order.exception.OrderNotFoundException;
import com.foodordering.order.model.Order;
import com.foodordering.order.model.OrderItem;
import com.foodordering.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestaurantServiceClient restaurantServiceClient;

    public OrderResponseDTO placeOrder(OrderRequestDTO dto) {
        log.info("Placing order for restaurant id: {}, customer: {}", dto.getRestaurantId(), dto.getCustomerName());

        // Validate restaurant via RestTemplate → Eureka
        RestaurantDTO restaurant = restaurantServiceClient.getRestaurantById(dto.getRestaurantId());
        if (!restaurant.isOpen()) {
            throw new com.foodordering.order.exception.RestaurantServiceException(
                    "Restaurant '" + restaurant.getName() + "' is currently closed and not accepting orders");
        }

        // Build order items and calculate total
        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

        Order order = Order.builder()
                .restaurantId(dto.getRestaurantId())
                .customerName(dto.getCustomerName())
                .customerPhone(dto.getCustomerPhone())
                .deliveryAddress(dto.getDeliveryAddress())
                .specialInstructions(dto.getSpecialInstructions())
                .totalAmount(0.0)
                .build();

        Order savedOrder = orderRepository.save(order);

        for (OrderItemRequestDTO itemReq : dto.getItems()) {
            // Validate each menu item via RestTemplate → Eureka
            MenuItemDTO menuItem = restaurantServiceClient.getMenuItemById(itemReq.getMenuItemId());

            if (!menuItem.isAvailable()) {
                throw new com.foodordering.order.exception.RestaurantServiceException(
                        "Menu item '" + menuItem.getName() + "' is currently unavailable");
            }
            if (!menuItem.getRestaurantId().equals(dto.getRestaurantId())) {
                throw new IllegalArgumentException(
                        "Menu item '" + menuItem.getName() + "' does not belong to the selected restaurant");
            }

            double subtotal = menuItem.getPrice() * itemReq.getQuantity();
            totalAmount += subtotal;

            OrderItem orderItem = OrderItem.builder()
                    .menuItemId(menuItem.getId())
                    .itemName(menuItem.getName())
                    .unitPrice(menuItem.getPrice())
                    .quantity(itemReq.getQuantity())
                    .subtotal(subtotal)
                    .order(savedOrder)
                    .build();
            orderItems.add(orderItem);
        }

        savedOrder.setOrderItems(orderItems);
        savedOrder.setTotalAmount(totalAmount);
        Order finalOrder = orderRepository.save(savedOrder);

        log.info("Order placed successfully with id: {}, total: {}", finalOrder.getId(), totalAmount);
        return mapToResponse(finalOrder, restaurant.getName());
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
        String restaurantName = getRestaurantName(order.getRestaurantId());
        return mapToResponse(order, restaurantName);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(o -> mapToResponse(o, getRestaurantName(o.getRestaurantId())))
                .collect(Collectors.toList());
    }


    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        orderRepository.delete(order);
        log.info("Order {} deleted", orderId);
    }

    private String getRestaurantName(Long restaurantId) {
        try {
            return restaurantServiceClient.getRestaurantById(restaurantId).getName();
        } catch (Exception e) {
            return "Unknown Restaurant";
        }
    }

    private OrderResponseDTO mapToResponse(Order order, String restaurantName) {
        List<OrderItemResponseDTO> itemDTOs = order.getOrderItems() == null ? List.of() :
                order.getOrderItems().stream()
                        .map(i -> OrderItemResponseDTO.builder()
                                .id(i.getId())
                                .menuItemId(i.getMenuItemId())
                                .itemName(i.getItemName())
                                .unitPrice(i.getUnitPrice())
                                .quantity(i.getQuantity())
                                .subtotal(i.getSubtotal())
                                .build())
                        .collect(Collectors.toList());

        return OrderResponseDTO.builder()
                .id(order.getId())
                .restaurantId(order.getRestaurantId())
                .restaurantName(restaurantName)
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .deliveryAddress(order.getDeliveryAddress())
                .totalAmount(order.getTotalAmount())
                .specialInstructions(order.getSpecialInstructions())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(itemDTOs)
                .build();
    }
}
