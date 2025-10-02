package com.restoconnect.config;

import com.restoconnect.model.*;
import com.restoconnect.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RestaurantTableRepository tableRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize users if not exists
        if (userRepository.count() == 0) {
            userRepository.save(new User("Admin User", "admin@restoconnect.com", 
                passwordEncoder.encode("password123"), User.Role.ADMIN));
            userRepository.save(new User("Chef Mario", "chef@restoconnect.com", 
                passwordEncoder.encode("password123"), User.Role.CHEF));
            userRepository.save(new User("John Doe", "john@example.com", 
                passwordEncoder.encode("password123"), User.Role.USER));
        }

        // Initialize tables if not exists
        if (tableRepository.count() == 0) {
            for (int i = 1; i <= 8; i++) {
                tableRepository.save(new RestaurantTable(i, i <= 4 ? 2 : 4));
            }
        }

        // Initialize menu items if not exists
        if (menuItemRepository.count() == 0) {
            menuItemRepository.save(new MenuItem("Caesar Salad", "Fresh romaine lettuce with parmesan cheese", 
                new BigDecimal("12.99"), "Appetizer", "https://images.unsplash.com/photo-1546793665-c74683f339c1?w=300", 10));
            menuItemRepository.save(new MenuItem("Grilled Salmon", "Fresh Atlantic salmon with lemon butter sauce", 
                new BigDecimal("24.99"), "Main Course", "https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=300", 20));
            menuItemRepository.save(new MenuItem("Chocolate Cake", "Rich chocolate cake with vanilla ice cream", 
                new BigDecimal("9.99"), "Dessert", "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=300", 5));
        }

        // Initialize sample orders if not exists
        if (orderRepository.count() == 0) {
            User user = userRepository.findByEmail("john@example.com").orElse(null);
            RestaurantTable table = tableRepository.findAll().get(0);
            MenuItem menuItem = menuItemRepository.findAll().get(0);
            
            if (user != null && table != null) {
                Order order = new Order(user, table, new BigDecimal("12.99"), "No onions please");
                order.setStatus(Order.Status.PREPARING);
                order = orderRepository.save(order);
                
                OrderItem orderItem = new OrderItem(order, menuItem, 1, menuItem.getPrice());
                orderItemRepository.save(orderItem);
            }
        }
    }
}