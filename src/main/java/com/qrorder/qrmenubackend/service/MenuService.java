package com.qrorder.qrmenubackend.service;

import com.qrorder.qrmenubackend.dto.MenuItemRequest;
import com.qrorder.qrmenubackend.entity.MenuItem;
import com.qrorder.qrmenubackend.entity.Restaurant;
import com.qrorder.qrmenubackend.repository.MenuItemRepository;
import com.qrorder.qrmenubackend.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    public List<MenuItem> getMenu(Long restaurantId, boolean includeUnavailable) {
        if (includeUnavailable) {
            return menuItemRepository.findByRestaurantId(restaurantId);
        }
        return menuItemRepository.findByRestaurantIdAndAvailableTrue(restaurantId);
    }

    public MenuItem createMenuItem(MenuItemRequest req) {
        if (req.getRestaurantId() == null || req.getName() == null || req.getPrice() == null) {
            throw new IllegalArgumentException("restaurantId, name, and price are required");
        }
        Restaurant restaurant = restaurantRepository.findById(req.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + req.getRestaurantId()));

        MenuItem item = new MenuItem();
        item.setRestaurant(restaurant);
        item.setName(req.getName());
        item.setDescription(req.getDescription());
        item.setPrice(req.getPrice());
        item.setCategory(req.getCategory() != null ? req.getCategory() : "General");
        item.setVeg(req.isVeg());
        item.setAvailable(req.isAvailable());
        item.setImageUrl(req.getImageUrl());
        return menuItemRepository.save(item);
    }

    public MenuItem updateMenuItem(Long id, MenuItemRequest req) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + id));
        if (req.getName() != null) item.setName(req.getName());
        if (req.getDescription() != null) item.setDescription(req.getDescription());
        if (req.getPrice() != null) item.setPrice(req.getPrice());
        if (req.getCategory() != null) item.setCategory(req.getCategory());
        item.setVeg(req.isVeg());
        item.setAvailable(req.isAvailable());
        item.setImageUrl(req.getImageUrl());
        return menuItemRepository.save(item);
    }

    public MenuItem toggleAvailability(Long id, boolean available) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + id));
        item.setAvailable(available);
        return menuItemRepository.save(item);
    }

    public void deleteMenuItem(Long id) {
        menuItemRepository.deleteById(id);
    }
}
