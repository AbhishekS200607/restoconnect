package com.restoconnect.controller;

import com.restoconnect.model.Order;
import com.restoconnect.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/chef")
@CrossOrigin(origins = "*")
public class ChefController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @GetMapping("/orders")
    public ResponseEntity<?> getActiveOrders() {
        try {
            List<Order> orders = orderService.getActiveOrders();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.ok("[]");
        }
    }

    @GetMapping("/orders/test")
    public ResponseEntity<String> testOrders() {
        try {
            List<Order> orders = orderService.getActiveOrders();
            return ResponseEntity.ok("Active orders count: " + orders.size());
        } catch (Exception e) {
            return ResponseEntity.ok("Error: " + e.getMessage());
        }
    }

    @PutMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId, @RequestBody Map<String, String> request) {
        String status = request.get("status");
        Order.Status orderStatus = Order.Status.valueOf(status);
        Order updatedOrder = orderService.updateOrderStatus(orderId, orderStatus);
        
        // Send WebSocket notification to user
        messagingTemplate.convertAndSend("/topic/order/" + orderId, updatedOrder);
        
        return ResponseEntity.ok(updatedOrder);
    }
}