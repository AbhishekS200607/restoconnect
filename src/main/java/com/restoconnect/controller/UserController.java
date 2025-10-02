package com.restoconnect.controller;

import com.restoconnect.exception.ResourceNotFoundException;
import com.restoconnect.model.*;
import com.restoconnect.repository.*;
import com.restoconnect.model.Cart;
import com.restoconnect.model.CartItem;
import com.restoconnect.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartRepository cartRepository;

    @GetMapping("/tables")
    public List<RestaurantTable> getAllTables() {
        return tableRepository.findAll();
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> bookTable(@RequestBody Map<String, Object> request, Authentication auth) {
        Long tableId = Long.valueOf(request.get("tableId").toString());
        RestaurantTable table = tableRepository.findById(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

        if (table.getStatus() == RestaurantTable.Status.BOOKED) {
            return ResponseEntity.badRequest().body("Table is already booked");
        }

        User user = userRepository.findByEmail(auth.getName()).get();
        Booking booking = new Booking(user, table, LocalDateTime.now());
        bookingRepository.save(booking);

        table.setStatus(RestaurantTable.Status.BOOKED);
        tableRepository.save(table);

        return ResponseEntity.ok("Table booked successfully");
    }

    @GetMapping("/menu")
    public List<MenuItem> getMenu() {
        return menuItemRepository.findAll();
    }

    @Autowired
    private OrderItemRepository orderItemRepository;

    @PostMapping("/orders")
    public ResponseEntity<?> placeOrder(@RequestBody Map<String, Object> request) {
        try {
            Long tableId = Long.valueOf(request.get("tableId").toString());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");
            String specialRequests = (String) request.get("specialRequests");
            Long userId = request.get("userId") != null ? Long.valueOf(request.get("userId").toString()) : 1L;

            // Get user by ID from request
            User user = userRepository.findById(userId)
                    .orElse(userRepository.findAll().get(0));
            RestaurantTable table = tableRepository.findById(tableId)
                    .orElseThrow(() -> new ResourceNotFoundException("Table not found"));

            BigDecimal totalPrice = BigDecimal.ZERO;
            Order order = new Order(user, table, totalPrice, specialRequests);
            order = orderRepository.save(order);

            for (Map<String, Object> item : items) {
                Long menuItemId = Long.valueOf(item.get("menuItemId").toString());
                Integer quantity = Integer.valueOf(item.get("quantity").toString());
                
                MenuItem menuItem = menuItemRepository.findById(menuItemId)
                        .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
                
                BigDecimal itemTotal = menuItem.getPrice().multiply(BigDecimal.valueOf(quantity));
                totalPrice = totalPrice.add(itemTotal);
                
                OrderItem orderItem = new OrderItem(order, menuItem, quantity, menuItem.getPrice());
                orderItemRepository.save(orderItem);
            }

            order.setTotalPrice(totalPrice);
            return ResponseEntity.ok(orderService.saveOrder(order));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating order: " + e.getMessage());
        }
    }

    @PostMapping("/orders/test")
    public ResponseEntity<?> createTestOrder() {
        try {
            User user = userRepository.findAll().get(0);
            RestaurantTable table = tableRepository.findAll().get(0);
            MenuItem menuItem = menuItemRepository.findAll().get(0);
            
            Order order = new Order(user, table, menuItem.getPrice(), "Test order");
            order = orderRepository.save(order);
            
            OrderItem orderItem = new OrderItem(order, menuItem, 1, menuItem.getPrice());
            orderItemRepository.save(orderItem);
            
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/orders/{orderId}")
    public Order getOrder(@PathVariable Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }
    
    @PutMapping("/orders/{orderId}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable Long orderId) {
        try {
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
            order.setStatus(Order.Status.COMPLETED);
            orderRepository.save(order);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error completing order: " + e.getMessage());
        }
    }

    @PostMapping("/feedback")
    public ResponseEntity<?> submitFeedback(@RequestBody Map<String, Object> request) {
        try {
            Integer rating = Integer.valueOf(request.get("rating").toString());
            String comment = (String) request.get("comment");
            Integer serviceRating = request.get("serviceRating") != null ? 
                Integer.valueOf(request.get("serviceRating").toString()) : null;
            Integer foodRating = request.get("foodRating") != null ? 
                Integer.valueOf(request.get("foodRating").toString()) : null;
            Long userId = request.get("userId") != null ? Long.valueOf(request.get("userId").toString()) : 1L;

            // Get user by ID from request
            User user = userRepository.findById(userId)
                    .orElse(userRepository.findAll().get(0));
            
            if (user == null) {
                return ResponseEntity.badRequest().body("No user found");
            }
            
            Feedback feedback = new Feedback(user, rating, comment);
            feedback.setServiceRating(serviceRating);
            feedback.setFoodRating(foodRating);
            Feedback savedFeedback = feedbackRepository.save(feedback);

            return ResponseEntity.ok(Map.of(
                "message", "Feedback submitted successfully",
                "feedbackId", savedFeedback.getId()
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Error submitting feedback: " + e.getMessage());
        }
    }

    @GetMapping("/cart")
    public ResponseEntity<?> getCart(Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).get();
        Cart cart = cartRepository.findByUser(user).orElse(new Cart());
        return ResponseEntity.ok(cart);
    }

    @PostMapping("/cart")
    public ResponseEntity<?> saveCart(@RequestBody Map<String, Object> request, Authentication auth) {
        User user = userRepository.findByEmail(auth.getName()).get();
        Cart cart = cartRepository.findByUser(user).orElse(new Cart());
        cart.setUser(user);
        
        if (request.get("tableId") != null) {
            Long tableId = Long.valueOf(request.get("tableId").toString());
            RestaurantTable table = tableRepository.findById(tableId).orElse(null);
            cart.setSelectedTable(table);
        }
        
        cart.setSpecialRequests((String) request.get("specialRequests"));
        cartRepository.save(cart);
        return ResponseEntity.ok("Cart saved");
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<?> getUser(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            
            return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "loyaltyPoints", user.getLoyaltyPoints(),
                "membershipTier", user.getMembershipTier()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error getting user: " + e.getMessage());
        }
    }

    @PostMapping("/users/{userId}/loyalty")
    public ResponseEntity<?> updateUserLoyaltyPoints(@PathVariable Long userId, @RequestBody Map<String, Integer> request) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            
            int points = request.get("loyaltyPoints");
            user.setLoyaltyPoints(points);
            user.setMembershipTier(calculateTier(points));
            userRepository.save(user);
            
            return ResponseEntity.ok(Map.of("message", "Loyalty points updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating loyalty points: " + e.getMessage());
        }
    }
    
    private String calculateTier(int points) {
        if (points >= 1000) return "Platinum";
        if (points >= 500) return "Gold";
        if (points >= 200) return "Silver";
        return "Bronze";
    }
}