package com.qrorder.qrmenubackend.repository;

import com.qrorder.qrmenubackend.entity.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByRestaurantIdOrderByTableNumberAsc(Long restaurantId);
}
