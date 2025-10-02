package com.restoconnect.service;

import com.restoconnect.model.Order;
import com.restoconnect.model.User;
import com.restoconnect.repository.OrderRepository;
import com.restoconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private UserRepository userRepository;

    public Order saveOrder(Order order) {
        Order savedOrder = orderRepository.save(order);
        
        // Update loyalty points
        User user = savedOrder.getUser();
        int pointsEarned = savedOrder.getTotalPrice().intValue() / 10;
        user.setLoyaltyPoints(user.getLoyaltyPoints() + pointsEarned);
        user.setMembershipTier(calculateTier(user.getLoyaltyPoints()));
        userRepository.save(user);
        
        // Notify chef about new order
        messagingTemplate.convertAndSend("/topic/chef/orders", savedOrder);
        return savedOrder;
    }
    
    private String calculateTier(int points) {
        if (points >= 1000) return "Platinum";
        if (points >= 500) return "Gold";
        if (points >= 200) return "Silver";
        return "Bronze";
    }

    public Order updateOrderStatus(Long orderId, Order.Status status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        
        // Notify user about order status update
        messagingTemplate.convertAndSend("/topic/user/" + order.getUser().getId() + "/orders", updatedOrder);
        return updatedOrder;
    }

    public List<Order> getActiveOrders() {
        return orderRepository.findByStatusIn(Arrays.asList(Order.Status.PLACED, Order.Status.PREPARING));
    }

    public List<Order> getTodaysOrders() {
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return orderRepository.findTodaysOrders(startOfDay);
    }
}