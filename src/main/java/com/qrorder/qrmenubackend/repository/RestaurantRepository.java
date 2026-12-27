package com.qrorder.qrmenubackend.repository;

import com.qrorder.qrmenubackend.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
