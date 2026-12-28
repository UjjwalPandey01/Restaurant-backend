package com.qrorder.qrmenubackend.config;

import com.qrorder.qrmenubackend.entity.MenuItem;
import com.qrorder.qrmenubackend.entity.Restaurant;
import com.qrorder.qrmenubackend.entity.RestaurantTable;
import com.qrorder.qrmenubackend.entity.StaffUser;
import com.qrorder.qrmenubackend.repository.MenuItemRepository;
import com.qrorder.qrmenubackend.repository.RestaurantRepository;
import com.qrorder.qrmenubackend.repository.RestaurantTableRepository;
import com.qrorder.qrmenubackend.repository.StaffUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

// Disabled so Neon DB starts completely empty for manual cafe & user setup.
// Uncomment @Component below if you ever want to re-seed demo data.
// @Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private StaffUserRepository staffUserRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Restaurant restaurant;
        if (restaurantRepository.count() == 0) {
            restaurant = new Restaurant();
            restaurant.setName("Spice Hub Cafe");
            restaurant.setPhone("9876543210");
            restaurant.setAddress("MG Road, Bengaluru");
            restaurant.setUpiId("spicehub@upi");
            restaurant = restaurantRepository.save(restaurant);

            for (int i = 1; i <= 5; i++) {
                RestaurantTable table = new RestaurantTable();
                table.setRestaurant(restaurant);
                table.setTableNumber(i);
                tableRepository.save(table);
            }

            List<MenuItem> items = List.of(
                    createItem(restaurant, "Paneer Tikka", "Char-grilled cottage cheese with spices", "240.00", "Starters", true),
                    createItem(restaurant, "Crispy Corn", "Golden fried sweet corn tossed in pepper", "180.00", "Starters", true),
                    createItem(restaurant, "Chicken 65", "Spicy South Indian fried chicken", "270.00", "Starters", false),
                    createItem(restaurant, "Butter Paneer Masala", "Creamy tomato gravy with soft paneer", "290.00", "Mains", true),
                    createItem(restaurant, "Veg Biryani", "Fragrant basmati rice with mixed vegetables", "250.00", "Mains", true),
                    createItem(restaurant, "Chicken Dum Biryani", "Slow-cooked spiced chicken & basmati rice", "320.00", "Mains", false),
                    createItem(restaurant, "Cold Coffee", "Chilled blended coffee with ice cream", "140.00", "Beverages", true),
                    createItem(restaurant, "Fresh Lime Soda", "Refreshing sweet & salted lime soda", "90.00", "Beverages", true)
            );
            menuItemRepository.saveAll(items);
        } else {
            restaurant = restaurantRepository.findAll().get(0);
        }

        if (staffUserRepository.count() == 0) {
            createUser(restaurant, "admin", "admin123", "Owner Admin", StaffUser.Role.ADMIN);
            createUser(restaurant, "cashier", "cashier123", "Counter Cashier", StaffUser.Role.CASHIER);
            createUser(restaurant, "kitchen", "kitchen123", "Head Chef", StaffUser.Role.KITCHEN);
        }
    }

    private void createUser(Restaurant restaurant, String username, String rawPassword, String fullName, StaffUser.Role role) {
        StaffUser user = new StaffUser();
        user.setRestaurant(restaurant);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        staffUserRepository.save(user);
    }

    private MenuItem createItem(Restaurant restaurant, String name, String desc, String price, String category, boolean veg) {
        MenuItem item = new MenuItem();
        item.setRestaurant(restaurant);
        item.setName(name);
        item.setDescription(desc);
        item.setPrice(new BigDecimal(price));
        item.setCategory(category);
        item.setVeg(veg);
        item.setAvailable(true);
        return item;
    }
}
