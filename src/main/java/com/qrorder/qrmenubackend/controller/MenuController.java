package com.qrorder.qrmenubackend.controller;

import com.qrorder.qrmenubackend.dto.MenuItemRequest;
import com.qrorder.qrmenubackend.entity.MenuItem;
import com.qrorder.qrmenubackend.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    @GetMapping("/{restaurantId}")
    public List<MenuItem> getMenu(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "false") boolean includeUnavailable
    ) {
        return menuService.getMenu(restaurantId, includeUnavailable);
    }

    @PostMapping
    public MenuItem createMenuItem(@RequestBody MenuItemRequest req) {
        return menuService.createMenuItem(req);
    }

    @PutMapping("/{id}")
    public MenuItem updateMenuItem(@PathVariable Long id, @RequestBody MenuItemRequest req) {
        return menuService.updateMenuItem(id, req);
    }

    @PatchMapping("/{id}/availability")
    public MenuItem toggleAvailability(@PathVariable Long id, @RequestParam boolean available) {
        return menuService.toggleAvailability(id, available);
    }

    @DeleteMapping("/{id}")
    public void deleteMenuItem(@PathVariable Long id) {
        menuService.deleteMenuItem(id);
    }
}
