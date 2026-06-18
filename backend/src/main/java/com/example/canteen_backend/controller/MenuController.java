package com.example.canteen_backend.controller;

import com.example.canteen_backend.entity.MenuItem;
import com.example.canteen_backend.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    public ResponseEntity<?> getAllMenuItems(
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int limit) {
        try {
            java.util.Map<String, Object> responseData = menuService.getAllMenuItems(available, category, search, page, limit);
            java.util.Map<String, Object> finalResponse = new java.util.HashMap<>(responseData);
            finalResponse.put("success", true);
            return ResponseEntity.ok(finalResponse);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getMenuItem(@PathVariable Integer id) {
        return menuService.getMenuItemById(id)
                .map(item -> ResponseEntity.ok(Map.of("success", true, "data", item)))
                .orElse(ResponseEntity.status(404).body(Map.of("success", false, "message", "Menu item not found")));
    }

    @PostMapping
    public ResponseEntity<?> createMenuItem(@RequestBody MenuItem item) {
        try {
            MenuItem savedItem = menuService.createMenuItem(item);
            return ResponseEntity.status(201).body(Map.of("success", true, "data", savedItem, "message", "Item added successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateMenuItem(@PathVariable Integer id, @RequestBody MenuItem item) {
        try {
            MenuItem updatedItem = menuService.updateMenuItem(id, item);
            return ResponseEntity.ok(Map.of("success", true, "data", updatedItem, "message", "Item updated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMenuItem(@PathVariable Integer id) {
        try {
            menuService.deleteMenuItem(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Item deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }
}
