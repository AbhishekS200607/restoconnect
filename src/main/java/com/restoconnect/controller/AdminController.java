package com.restoconnect.controller;

import com.restoconnect.exception.ResourceNotFoundException;
import com.restoconnect.model.*;
import com.restoconnect.repository.*;
import com.restoconnect.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderService orderService;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalUsers", userRepository.count());
        dashboard.put("totalTables", tableRepository.count());
        dashboard.put("todaysOrders", orderService.getTodaysOrders().size());
        
        BigDecimal todaysRevenue = orderService.getTodaysOrders().stream()
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboard.put("todaysRevenue", todaysRevenue);
        
        return dashboard;
    }

    // User Management
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/users")
    public User createUser(@RequestBody User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @PutMapping("/users/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        user.setFullName(userDetails.getFullName());
        user.setEmail(userDetails.getEmail());
        user.setRole(userDetails.getRole());
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }
        
        return userRepository.save(user);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Table Management
    @GetMapping("/tables")
    public List<RestaurantTable> getAllTables() {
        return tableRepository.findAll();
    }

    @PostMapping("/tables")
    public RestaurantTable createTable(@RequestBody RestaurantTable table) {
        return tableRepository.save(table);
    }

    @PutMapping("/tables/{id}")
    public RestaurantTable updateTable(@PathVariable Long id, @RequestBody RestaurantTable tableDetails) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
        
        table.setTableNumber(tableDetails.getTableNumber());
        table.setCapacity(tableDetails.getCapacity());
        table.setStatus(tableDetails.getStatus());
        
        return tableRepository.save(table);
    }

    @DeleteMapping("/tables/{id}")
    public ResponseEntity<?> deleteTable(@PathVariable Long id) {
        tableRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Menu Management
    @GetMapping("/menu")
    public List<MenuItem> getAllMenuItems() {
        return menuItemRepository.findAll();
    }

    @PostMapping("/menu")
    public MenuItem createMenuItem(@RequestBody MenuItem menuItem) {
        return menuItemRepository.save(menuItem);
    }

    @PutMapping("/menu/{id}")
    public MenuItem updateMenuItem(@PathVariable Long id, @RequestBody MenuItem menuItemDetails) {
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));
        
        menuItem.setName(menuItemDetails.getName());
        menuItem.setDescription(menuItemDetails.getDescription());
        menuItem.setPrice(menuItemDetails.getPrice());
        menuItem.setCategory(menuItemDetails.getCategory());
        menuItem.setImageUrl(menuItemDetails.getImageUrl());
        menuItem.setPrepTimeMinutes(menuItemDetails.getPrepTimeMinutes());
        
        return menuItemRepository.save(menuItem);
    }

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<?> deleteMenuItem(@PathVariable Long id) {
        menuItemRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders() {
        try {
            List<Order> orders = orderRepository.findAll();
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.ok("[]");
        }
    }

    @GetMapping("/orders/test")
    public ResponseEntity<String> testOrders() {
        try {
            long count = orderRepository.count();
            return ResponseEntity.ok("Orders count: " + count);
        } catch (Exception e) {
            return ResponseEntity.ok("Error: " + e.getMessage());
        }
    }

    @GetMapping("/feedback")
    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    @GetMapping("/customers")
    public ResponseEntity<?> getCustomerAnalytics() {
        try {
            List<User> customers = userRepository.findByRole(User.Role.USER);
            List<Map<String, Object>> customerData = new java.util.ArrayList<>();
            
            for (User customer : customers) {
                Map<String, Object> data = new HashMap<>();
                data.put("name", customer.getFullName());
                data.put("email", customer.getEmail());
                
                List<Order> orders = orderRepository.findByUser(customer);
                data.put("orders", orders.size());
                
                BigDecimal revenue = orders.stream()
                    .map(Order::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("revenue", revenue);
                
                // Calculate tier based on points/orders
                String tier = "Bronze";
                if (orders.size() >= 10) tier = "Platinum";
                else if (orders.size() >= 5) tier = "Gold";
                else if (orders.size() >= 2) tier = "Silver";
                data.put("tier", tier);
                
                customerData.add(data);
            }
            
            return ResponseEntity.ok(customerData);
        } catch (Exception e) {
            return ResponseEntity.ok(new java.util.ArrayList<>());
        }
    }

    @GetMapping("/customers/{email}/orders")
    public ResponseEntity<?> getCustomerOrders(@PathVariable String email) {
        try {
            Optional<User> customerOpt = userRepository.findByEmail(email);
            if (!customerOpt.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            
            User customer = customerOpt.get();
            List<Order> orders = orderRepository.findByUser(customer);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.ok(new java.util.ArrayList<>());
        }
    }
}