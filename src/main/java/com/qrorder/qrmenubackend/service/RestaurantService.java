package com.qrorder.qrmenubackend.service;

import com.qrorder.qrmenubackend.entity.Restaurant;
import com.qrorder.qrmenubackend.entity.RestaurantTable;
import com.qrorder.qrmenubackend.repository.RestaurantRepository;
import com.qrorder.qrmenubackend.repository.RestaurantTableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RestaurantService {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    public Restaurant getRestaurant(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + id));
    }

    public Restaurant updateRestaurant(Long id, Restaurant updated) {
        Restaurant existing = getRestaurant(id);
        existing.setName(updated.getName());
        existing.setPhone(updated.getPhone());
        existing.setAddress(updated.getAddress());
        existing.setUpiId(updated.getUpiId());
        existing.setUpiQrUrl(updated.getUpiQrUrl());
        return restaurantRepository.save(existing);
    }

    public List<RestaurantTable> getTables(Long restaurantId) {
        return tableRepository.findByRestaurantIdOrderByTableNumberAsc(restaurantId);
    }

    @Transactional
    public List<RestaurantTable> generateTables(Long restaurantId, int count) {
        if (count < 1 || count > 100) {
            throw new IllegalArgumentException("Table count must be between 1 and 100");
        }
        Restaurant restaurant = getRestaurant(restaurantId);

        List<RestaurantTable> existing = tableRepository.findByRestaurantIdOrderByTableNumberAsc(restaurantId);
        tableRepository.deleteAll(existing);

        List<RestaurantTable> created = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            RestaurantTable table = new RestaurantTable();
            table.setRestaurant(restaurant);
            table.setTableNumber(i);
            created.add(table);
        }
        return tableRepository.saveAll(created);
    }
}
