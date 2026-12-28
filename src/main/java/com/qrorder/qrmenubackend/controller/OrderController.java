package com.qrorder.qrmenubackend.controller;

import com.qrorder.qrmenubackend.dto.PlaceOrderRequest;
import com.qrorder.qrmenubackend.dto.UpdateOrderStatusRequest;
import com.qrorder.qrmenubackend.entity.Order;
import com.qrorder.qrmenubackend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Order placeOrder(@RequestBody PlaceOrderRequest req) {
        return orderService.placeOrder(req);
    }

    @GetMapping("/{restaurantId}")
    public List<Order> getOrders(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "false") boolean activeOnly
    ) {
        return orderService.getOrders(restaurantId, activeOnly);
    }

    @GetMapping("/detail/{orderId}")
    public Order getOrderById(@PathVariable Long orderId) {
        return orderService.getOrderById(orderId);
    }

    @PatchMapping("/{orderId}/status")
    public Order updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody UpdateOrderStatusRequest req,
            Authentication auth
    ) {
        return orderService.updateOrderStatus(orderId, req, auth);
    }
}
