package com.qrorder.qrmenubackend.dto;

import com.qrorder.qrmenubackend.entity.StaffUser;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStaffRequest {
    private Long restaurantId;
    private String username;
    private String password;
    private String fullName;
    private StaffUser.Role role;
}
