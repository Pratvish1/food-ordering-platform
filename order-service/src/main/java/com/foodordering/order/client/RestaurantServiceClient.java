package com.foodordering.order.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodordering.order.exception.RestaurantServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

@Component
@RequiredArgsConstructor
@Slf4j
public class RestaurantServiceClient {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${restaurant-service.name}")
    private String restaurantServiceName;

    private String getBaseUrl() {
        return "http://" + restaurantServiceName;
    }

    // Forwards the JWT token from the current request to inter-service calls
    private HttpHeaders buildAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                headers.set("Authorization", authHeader);
            }
        }
        return headers;
    }

    public RestaurantDTO getRestaurantById(Long restaurantId) {
        String url = getBaseUrl() + "/api/restaurants/" + restaurantId;
        log.info("Calling restaurant-service: GET {}", url);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(buildAuthHeaders());
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.GET, entity, JsonNode.class);
            JsonNode data = response.getBody().get("data");
            return objectMapper.treeToValue(data, RestaurantDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RestaurantServiceException("Restaurant not found with id: " + restaurantId);
        } catch (Exception e) {
            log.error("Error calling restaurant-service", e);
            throw new RestaurantServiceException("Failed to reach Restaurant Service: " + e.getMessage());
        }
    }

    public MenuItemDTO getMenuItemById(Long menuItemId) {
        String url = getBaseUrl() + "/api/restaurants/menu/" + menuItemId;
        log.info("Calling restaurant-service: GET {}", url);
        try {
            HttpEntity<Void> entity = new HttpEntity<>(buildAuthHeaders());
            ResponseEntity<JsonNode> response = restTemplate.exchange(url, HttpMethod.GET, entity, JsonNode.class);
            JsonNode data = response.getBody().get("data");
            return objectMapper.treeToValue(data, MenuItemDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new RestaurantServiceException("Menu item not found with id: " + menuItemId);
        } catch (Exception e) {
            log.error("Error calling restaurant-service for menu item", e);
            throw new RestaurantServiceException("Failed to reach Restaurant Service: " + e.getMessage());
        }
    }
}
