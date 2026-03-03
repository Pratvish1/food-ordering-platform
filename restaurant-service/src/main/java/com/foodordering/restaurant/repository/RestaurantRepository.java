package com.foodordering.restaurant.repository;

import com.foodordering.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByIsOpen(boolean isOpen);
    List<Restaurant> findByCuisineTypeIgnoreCase(String cuisineType);

}
