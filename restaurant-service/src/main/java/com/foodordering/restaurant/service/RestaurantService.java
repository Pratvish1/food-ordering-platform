package com.foodordering.restaurant.service;

import com.foodordering.restaurant.dto.RestaurantRequestDTO;
import com.foodordering.restaurant.dto.RestaurantResponseDTO;
import com.foodordering.restaurant.dto.MenuItemResponseDTO;
import com.foodordering.restaurant.exception.RestaurantNotFoundException;
import com.foodordering.restaurant.model.Restaurant;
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
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public RestaurantResponseDTO createRestaurant(RestaurantRequestDTO dto) {
        log.info("Creating new restaurant: {}", dto.getName());
        Restaurant restaurant = Restaurant.builder()
                .name(dto.getName())
                .cuisineType(dto.getCuisineType())
                .address(dto.getAddress())
                .phoneNumber(dto.getPhoneNumber())
                .isOpen(dto.isOpen())
                .build();
        Restaurant saved = restaurantRepository.save(restaurant);
        log.info("Restaurant created with id: {}", saved.getId());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public RestaurantResponseDTO getRestaurantById(Long id) {
        log.info("Fetching restaurant with id: {}", id);
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException(id));
        return mapToResponse(restaurant);
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponseDTO> getAllRestaurants() {
        log.info("Fetching all restaurants");
        return restaurantRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }


    public RestaurantResponseDTO updateRestaurant(Long id, RestaurantRequestDTO dto) {
        log.info("Updating restaurant with id: {}", id);
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException(id));
        restaurant.setName(dto.getName());
        restaurant.setCuisineType(dto.getCuisineType());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhoneNumber(dto.getPhoneNumber());
        restaurant.setOpen(dto.isOpen());
        Restaurant updated = restaurantRepository.save(restaurant);
        return mapToResponse(updated);
    }

    public void deleteRestaurant(Long id) {
        log.info("Deleting restaurant with id: {}", id);
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new RestaurantNotFoundException(id));
        restaurantRepository.delete(restaurant);
    }

    public RestaurantResponseDTO mapToResponse(Restaurant restaurant) {
        List<MenuItemResponseDTO> menuItemDTOs = restaurant.getMenuItems() == null ? List.of() :
                restaurant.getMenuItems().stream()
                        .map(item -> MenuItemResponseDTO.builder()
                                .id(item.getId())
                                .name(item.getName())
                                .description(item.getDescription())
                                .price(item.getPrice())
                                .category(item.getCategory())
                                .available(item.isAvailable())
                                .restaurantId(restaurant.getId())
                                .build())
                        .collect(Collectors.toList());

        return RestaurantResponseDTO.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .cuisineType(restaurant.getCuisineType())
                .address(restaurant.getAddress())
                .phoneNumber(restaurant.getPhoneNumber())
                .isOpen(restaurant.isOpen())
                .menuItems(menuItemDTOs)
                .build();
    }
}
