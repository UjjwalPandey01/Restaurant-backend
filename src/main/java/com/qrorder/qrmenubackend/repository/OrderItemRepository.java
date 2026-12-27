package com.qrorder.qrmenubackend.repository;

import com.qrorder.qrmenubackend.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
