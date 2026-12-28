package com.qrorder.qrmenubackend.controller;

import com.qrorder.qrmenubackend.dto.CreateStaffRequest;
import com.qrorder.qrmenubackend.dto.LoginRequest;
import com.qrorder.qrmenubackend.dto.LoginResponse;
import com.qrorder.qrmenubackend.entity.Restaurant;
import com.qrorder.qrmenubackend.entity.StaffUser;
import com.qrorder.qrmenubackend.repository.RestaurantRepository;
import com.qrorder.qrmenubackend.repository.StaffUserRepository;
import com.qrorder.qrmenubackend.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private StaffUserRepository staffUserRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest req) {
        if (req.getUsername() == null || req.getPassword() == null) {
            throw new IllegalArgumentException("Username and password are required");
        }
        StaffUser user = staffUserRepository.findByUsername(req.getUsername().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        Long restaurantId = user.getRestaurant().getId();
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name(), restaurantId);

        return new LoginResponse(token, user.getUsername(), user.getFullName(), user.getRole(), restaurantId);
    }

    @GetMapping("/users/{restaurantId}")
    public List<StaffUser> getStaffUsers(@PathVariable Long restaurantId) {
        return staffUserRepository.findByRestaurantId(restaurantId);
    }

    @PostMapping("/users")
    public StaffUser createStaffUser(@RequestBody CreateStaffRequest req) {
        if (req.getUsername() == null || req.getPassword() == null || req.getRole() == null) {
            throw new IllegalArgumentException("username, password, and role are required");
        }
        if (staffUserRepository.findByUsername(req.getUsername().trim()).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (req.getRestaurantId() == null) {
            throw new IllegalArgumentException("restaurantId is required");
        }
        Restaurant restaurant = restaurantRepository.findById(req.getRestaurantId())
                .orElseThrow(() -> new IllegalArgumentException("Restaurant not found: " + req.getRestaurantId()));

        StaffUser user = new StaffUser();
        user.setRestaurant(restaurant);
        user.setUsername(req.getUsername().trim());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName());
        user.setRole(req.getRole());
        return staffUserRepository.save(user);
    }

    @DeleteMapping("/users/{id}")
    public void deleteStaffUser(@PathVariable Long id) {
        staffUserRepository.deleteById(id);
    }
}
