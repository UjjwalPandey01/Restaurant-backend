package com.qrorder.qrmenubackend.dto;

import com.qrorder.qrmenubackend.entity.Order;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateOrderStatusRequest {
    private Order.OrderStatus orderStatus;
    private Order.PaymentStatus paymentStatus;
}
