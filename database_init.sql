-- RestoConnect Database Initialization Script
-- Run this script to set up initial data

-- Create database (if not using application.properties auto-creation)
-- CREATE DATABASE IF NOT EXISTS restoconnect;
-- USE restoconnect;

-- Insert sample users (passwords are 'password123' encoded with BCrypt)
INSERT INTO users (full_name, email, password, role) VALUES
('Admin User', 'admin@restoconnect.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'ADMIN'),
('Chef Mario', 'chef@restoconnect.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'CHEF'),
('John Doe', 'john@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'USER'),
('Jane Smith', 'jane@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'USER');

-- Insert sample restaurant tables
INSERT INTO restaurant_tables (table_number, capacity, status) VALUES
(1, 2, 'AVAILABLE'),
(2, 4, 'AVAILABLE'),
(3, 6, 'AVAILABLE'),
(4, 2, 'AVAILABLE'),
(5, 4, 'AVAILABLE'),
(6, 8, 'AVAILABLE'),
(7, 2, 'AVAILABLE'),
(8, 4, 'AVAILABLE');

-- Insert sample menu items
INSERT INTO menu_items (name, description, price, category, image_url, prep_time_minutes) VALUES
-- Appetizers
('Caesar Salad', 'Fresh romaine lettuce with parmesan cheese and croutons', 12.99, 'Appetizer', 'https://images.unsplash.com/photo-1546793665-c74683f339c1?w=300', 10),
('Garlic Bread', 'Toasted bread with garlic butter and herbs', 8.99, 'Appetizer', 'https://images.unsplash.com/photo-1573140247632-f8fd74997d5c?w=300', 8),
('Buffalo Wings', 'Spicy chicken wings with blue cheese dip', 14.99, 'Appetizer', 'https://images.unsplash.com/photo-1567620832903-9fc6debc209f?w=300', 15),

-- Main Courses
('Grilled Salmon', 'Fresh Atlantic salmon with lemon butter sauce', 24.99, 'Main Course', 'https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=300', 20),
('Ribeye Steak', 'Premium ribeye steak cooked to perfection', 32.99, 'Main Course', 'https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=300', 25),
('Chicken Parmesan', 'Breaded chicken breast with marinara and mozzarella', 19.99, 'Main Course', 'https://images.unsplash.com/photo-1565299624946-b28f40a0ca4b?w=300', 22),
('Vegetarian Pasta', 'Penne pasta with seasonal vegetables in olive oil', 16.99, 'Main Course', 'https://images.unsplash.com/photo-1621996346565-e3dbc353d2e5?w=300', 18),
('Fish and Chips', 'Beer-battered cod with crispy fries', 18.99, 'Main Course', 'https://images.unsplash.com/photo-1544982503-9f984c14501a?w=300', 20),

-- Desserts
('Chocolate Cake', 'Rich chocolate cake with vanilla ice cream', 9.99, 'Dessert', 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=300', 5),
('Tiramisu', 'Classic Italian dessert with coffee and mascarpone', 8.99, 'Dessert', 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=300', 5),
('Apple Pie', 'Homemade apple pie with cinnamon', 7.99, 'Dessert', 'https://images.unsplash.com/photo-1621303837174-89787a7d4729?w=300', 8),

-- Beverages
('Fresh Orange Juice', 'Freshly squeezed orange juice', 4.99, 'Beverage', 'https://images.unsplash.com/photo-1613478223719-2ab802602423?w=300', 3),
('Coffee', 'Premium roasted coffee', 3.99, 'Beverage', 'https://images.unsplash.com/photo-1497935586351-b67a49e012bf?w=300', 5),
('Iced Tea', 'Refreshing iced tea with lemon', 3.49, 'Beverage', 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=300', 3);

-- Insert sample feedback
INSERT INTO feedback (user_id, rating, comment, timestamp) VALUES
(3, 5, 'Excellent food and service! The salmon was perfectly cooked.', NOW() - INTERVAL 1 DAY),
(4, 4, 'Great atmosphere and delicious food. Will definitely come back!', NOW() - INTERVAL 2 DAY),
(3, 5, 'Outstanding experience. The staff was very friendly and professional.', NOW() - INTERVAL 3 DAY);