package com.qrorder.qrmenubackend.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MenuItemRequest {
    private Long restaurantId;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private boolean veg = true;
    private boolean available = true;
    private String imageUrl;
}
