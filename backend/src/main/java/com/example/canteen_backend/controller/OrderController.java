package com.example.canteen_backend.controller;

import com.example.canteen_backend.dto.OrderRequest;
import com.example.canteen_backend.entity.Order;
import com.example.canteen_backend.entity.OrderStatus;
import com.example.canteen_backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final com.example.canteen_backend.service.SseService sseService;

    @GetMapping("/stream")
    public org.springframework.web.servlet.mvc.method.annotation.SseEmitter streamOrders() {
        return sseService.addEmitter();
    }

    @GetMapping("/admin")
    public ResponseEntity<?> getAllOrders(Authentication authentication) {
        try {
            List<Order> orders = orderService.getAllOrders();
            return ResponseEntity.ok(Map.of("success", true, "data", orders));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }

    @GetMapping("/admin/stats")
    public ResponseEntity<?> getOrderStats(Authentication authentication) {
        try {
            return ResponseEntity.ok(Map.of("success", true, "data", orderService.getOrderStats()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }

    @GetMapping("/user")
    public ResponseEntity<?> getMyOrders(Authentication authentication) {
        try {
            List<Order> orders = orderService.getOrdersByUser(authentication.getName());
            return ResponseEntity.ok(Map.of("success", true, "data", orders));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }

    @PostMapping
    public ResponseEntity<?> placeOrder(Authentication authentication, @Valid @RequestBody OrderRequest request) {
        try {
            Order order = orderService.placeOrder(authentication.getName(), request);
            return ResponseEntity.status(201).body(Map.of("success", true, "data", order, "message", "Order placed successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        try {
            String statusStr = body.get("status");
            if (statusStr == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Status is required"));
            }
            OrderStatus status = OrderStatus.valueOf(statusStr);
            Order updatedOrder = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(Map.of("success", true, "data", updatedOrder, "message", "Order status updated"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Invalid status"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Server error"));
        }
    }
}
