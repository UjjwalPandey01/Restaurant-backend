package com.qrorder.qrmenubackend.dto;

import com.qrorder.qrmenubackend.entity.Order;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PlaceOrderRequest {

    @Getter
    @Setter
    public static class ItemRequest {
        private Long menuItemId;
        private Integer quantity;
        private String notes;
    }

    private Long restaurantId;
    private Integer tableNumber;
    private String customerName;
    private String customerPhone;
    private Order.PaymentMethod paymentMethod = Order.PaymentMethod.COUNTER;
    private List<ItemRequest> items;
}
