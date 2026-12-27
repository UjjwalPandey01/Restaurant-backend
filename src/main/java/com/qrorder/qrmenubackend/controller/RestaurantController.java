package com.qrorder.qrmenubackend.controller;

import com.qrorder.qrmenubackend.entity.Restaurant;
import com.qrorder.qrmenubackend.entity.RestaurantTable;
import com.qrorder.qrmenubackend.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @GetMapping("/{id}")
    public Restaurant getRestaurant(@PathVariable Long id) {
        return restaurantService.getRestaurant(id);
    }

    @PutMapping("/{id}")
    public Restaurant updateRestaurant(@PathVariable Long id, @RequestBody Restaurant updated) {
        return restaurantService.updateRestaurant(id, updated);
    }

    @GetMapping("/{id}/tables")
    public List<RestaurantTable> getTables(@PathVariable Long id) {
        return restaurantService.getTables(id);
    }

    @PostMapping("/{id}/tables")
    public List<RestaurantTable> generateTables(@PathVariable Long id, @RequestParam int count) {
        return restaurantService.generateTables(id, count);
    }
}
