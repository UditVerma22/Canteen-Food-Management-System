package com.example.canteen_backend.service;

import com.example.canteen_backend.dto.OrderRequest;
import com.example.canteen_backend.entity.*;
import com.example.canteen_backend.repository.MenuItemRepository;
import com.example.canteen_backend.repository.OrderRepository;
import com.example.canteen_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;
    private final SseService sseService;
    private final EmailService emailService;

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Order> getOrdersByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional
    public Order placeOrder(String userEmail, OrderRequest request) {
        User user = userRepository.findByEmail(userEmail).orElseThrow();

        Order order = Order.builder()
                .user(user)
                .totalAmount(request.getTotalAmount())
                .status(OrderStatus.received)
                .build();

        List<OrderItem> orderItems = request.getItems().stream().map(itemRequest -> {
            MenuItem menuItem = menuItemRepository.findById(itemRequest.getItemId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found"));
            return OrderItem.builder()
                    .order(order)
                    .menuItem(menuItem)
                    .quantity(itemRequest.getQuantity())
                    .price(itemRequest.getPrice())
                    .build();
        }).collect(Collectors.toList());

        order.setItems(orderItems);

        Order saved = orderRepository.save(order);
        try { 
            sseService.sendOrderUpdate(saved); 
            emailService.sendOrderConfirmation(userEmail, saved.getId());
        } catch (Exception e) {}
        return saved;
    }

    public Order updateOrderStatus(Integer id, OrderStatus status) {
        Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        Order saved = orderRepository.save(order);
        try { 
            sseService.sendOrderUpdate(saved); 
            emailService.sendOrderStatusUpdate(saved.getUser().getEmail(), saved.getId(), status.name());
        } catch (Exception e) {}
        return saved;
    }

    public java.util.Map<String, Object> getOrderStats() {
        return java.util.Map.of(
            "totalOrders", orderRepository.count(),
            "todayOrders", orderRepository.countTodayOrders(),
            "todaySales", orderRepository.sumTodaySales(),
            "activeOrders", orderRepository.countActiveOrders()
        );
    }
}
