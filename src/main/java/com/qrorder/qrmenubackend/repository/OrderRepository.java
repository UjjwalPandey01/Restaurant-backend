package com.qrorder.qrmenubackend.repository;

import com.qrorder.qrmenubackend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByRestaurantIdOrderByCreatedAtDesc(Long restaurantId);
    List<Order> findByRestaurantIdAndOrderStatusInOrderByCreatedAtAsc(
            Long restaurantId,
            List<Order.OrderStatus> statuses
    );
}
