package com.qrorder.qrmenubackend.service;

import com.qrorder.qrmenubackend.dto.PlaceOrderRequest;
import com.qrorder.qrmenubackend.dto.UpdateOrderStatusRequest;
import com.qrorder.qrmenubackend.entity.MenuItem;
import com.qrorder.qrmenubackend.entity.Order;
import com.qrorder.qrmenubackend.entity.OrderItem;
import com.qrorder.qrmenubackend.entity.Restaurant;
import com.qrorder.qrmenubackend.repository.MenuItemRepository;
import com.qrorder.qrmenubackend.repository.OrderRepository;
import com.qrorder.qrmenubackend.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Transactional
    public Order placeOrder(PlaceOrderRequest req) {
        if (req.getRestaurantId() == null || req.getTableNumber() == null
                || req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("restaurantId, tableNumber, and at least one item are required");
        }

        Restaurant restaurant = restaurantRepository.findById(req.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + req.getRestaurantId()));

        Order order = new Order();
        order.setRestaurant(restaurant);
        order.setTableNumber(req.getTableNumber());
        order.setCustomerName(req.getCustomerName());
        order.setCustomerPhone(req.getCustomerPhone());
        order.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod() : Order.PaymentMethod.COUNTER);
        order.setPaymentStatus(Order.PaymentStatus.PENDING);
        order.setOrderStatus(Order.OrderStatus.NEW);

        BigDecimal total = BigDecimal.ZERO;
        for (PlaceOrderRequest.ItemRequest itemReq : req.getItems()) {
            if (itemReq.getQuantity() == null || itemReq.getQuantity() < 1) {
                throw new IllegalArgumentException("Item quantity must be at least 1");
            }
            MenuItem menuItem = menuItemRepository.findById(itemReq.getMenuItemId())
                    .orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + itemReq.getMenuItemId()));
            if (!menuItem.isAvailable()) {
                throw new IllegalArgumentException("Item is currently out of stock: " + menuItem.getName());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setItemName(menuItem.getName());
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(menuItem.getPrice());
            orderItem.setNotes(itemReq.getNotes());

            order.getItems().add(orderItem);
            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public List<Order> getOrders(Long restaurantId, boolean activeOnly) {
        if (activeOnly) {
            return orderRepository.findByRestaurantIdAndOrderStatusInOrderByCreatedAtAsc(
                    restaurantId,
                    List.of(Order.OrderStatus.NEW, Order.OrderStatus.PREPARING)
            );
        }
        return orderRepository.findByRestaurantIdOrderByCreatedAtDesc(restaurantId);
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
    }

    public Order updateOrderStatus(Long orderId, UpdateOrderStatusRequest req, Authentication auth) {
        Order order = getOrderById(orderId);
        boolean isAdmin = hasRole(auth, "ROLE_ADMIN");
        boolean isKitchen = hasRole(auth, "ROLE_KITCHEN");
        boolean isCashier = hasRole(auth, "ROLE_CASHIER");

        if (req.getOrderStatus() != null) {
            if (!isAdmin && !isKitchen) {
                throw new IllegalArgumentException("Only Kitchen or Admin can update cooking status");
            }
            order.setOrderStatus(req.getOrderStatus());
        }
        if (req.getPaymentStatus() != null) {
            if (!isAdmin && !isCashier) {
                throw new IllegalArgumentException("Only Cashier or Admin can update payment status");
            }
            order.setPaymentStatus(req.getPaymentStatus());
        }
        return orderRepository.save(order);
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }
}
