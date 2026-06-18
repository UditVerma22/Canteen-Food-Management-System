package com.example.canteen_backend.service;

import org.springframework.stereotype.Service;

@Service
public class EmailService {

    public void sendOrderConfirmation(String toEmail, Integer orderId) {
        System.out.println("\n=================================================");
        System.out.println("MOCK EMAIL SENT TO: " + toEmail);
        System.out.println("SUBJECT: Order Confirmation - #" + orderId);
        System.out.println("BODY: Thank you for your order! It has been placed successfully.");
        System.out.println("=================================================\n");
    }

    public void sendOrderStatusUpdate(String toEmail, Integer orderId, String status) {
        System.out.println("\n=================================================");
        System.out.println("MOCK EMAIL SENT TO: " + toEmail);
        System.out.println("SUBJECT: Order #" + orderId + " Update");
        System.out.println("BODY: Your order status has been updated to: " + status.toUpperCase());
        System.out.println("=================================================\n");
    }
}
