package com.foodordering.restaurant.service;

import com.foodordering.restaurant.dto.MenuItemRequestDTO;
import com.foodordering.restaurant.dto.MenuItemResponseDTO;
import com.foodordering.restaurant.exception.MenuItemNotFoundException;
import com.foodordering.restaurant.exception.RestaurantNotFoundException;
import com.foodordering.restaurant.model.MenuItem;
import com.foodordering.restaurant.model.Restaurant;
import com.foodordering.restaurant.repository.MenuItemRepository;
import com.foodordering.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuItemResponseDTO addMenuItem(Long restaurantId, MenuItemRequestDTO dto) {
        log.info("Adding menu item '{}' to restaurant id: {}", dto.getName(), restaurantId);
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));

        MenuItem menuItem = MenuItem.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .category(dto.getCategory())
                .available(dto.isAvailable())
                .restaurant(restaurant)
                .build();

        MenuItem saved = menuItemRepository.save(menuItem);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public MenuItemResponseDTO getMenuItemById(Long itemId) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new MenuItemNotFoundException(itemId));
        return mapToResponse(item);
    }

    @Transactional(readOnly = true)
    public List<MenuItemResponseDTO> getMenuByRestaurant(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RestaurantNotFoundException(restaurantId);
        }
        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public MenuItemResponseDTO mapToResponse(MenuItem item) {
        return MenuItemResponseDTO.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .category(item.getCategory())
                .available(item.isAvailable())
                .restaurantId(item.getRestaurant().getId())
                .build();
    }
}
