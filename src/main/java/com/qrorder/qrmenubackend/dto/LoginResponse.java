package com.qrorder.qrmenubackend.dto;

import com.qrorder.qrmenubackend.entity.StaffUser;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private String fullName;
    private StaffUser.Role role;
    private Long restaurantId;
}
