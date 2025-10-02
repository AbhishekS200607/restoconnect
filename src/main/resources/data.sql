-- Insert default users with loyalty points
INSERT IGNORE INTO users (full_name, email, password, role, loyalty_points, membership_tier) VALUES 
('Admin User', 'admin@restoconnect.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'ADMIN', 0, 'Bronze'),
('Chef Mario', 'chef@restoconnect.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'CHEF', 0, 'Bronze'),
('John Doe', 'john@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'USER', 129, 'Bronze'),
('Platinum User', 'platinum@restoconnect.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'USER', 1200, 'Platinum');

-- Update existing users with loyalty points
UPDATE users SET loyalty_points = 129, membership_tier = 'Bronze' WHERE email = 'john@example.com';
UPDATE users SET loyalty_points = 1200, membership_tier = 'Platinum' WHERE email = 'platinum@restoconnect.com';

-- Insert default tables
INSERT IGNORE INTO restaurant_tables (table_number, capacity, status) VALUES 
(1, 2, 'AVAILABLE'),
(2, 4, 'AVAILABLE'),
(3, 6, 'AVAILABLE'),
(4, 2, 'AVAILABLE'),
(5, 4, 'AVAILABLE'),
(6, 8, 'AVAILABLE');

-- Insert default menu items
INSERT IGNORE INTO menu_items (name, description, price, category, image_url, prep_time_minutes) VALUES 
('Margherita Pizza', 'Classic pizza with tomato sauce, mozzarella, and basil', 299.00, 'MAIN_COURSE', 'https://images.unsplash.com/photo-1604382354936-07c5d9983bd3?w=300', 15),
('Caesar Salad', 'Fresh romaine lettuce with caesar dressing and croutons', 199.00, 'APPETIZER', 'https://images.unsplash.com/photo-1546793665-c74683f339c1?w=300', 10),
('Grilled Chicken', 'Tender grilled chicken breast with herbs', 399.00, 'MAIN_COURSE', 'https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=300', 20),
('Chocolate Cake', 'Rich chocolate cake with chocolate frosting', 149.00, 'DESSERT', 'https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=300', 5),
('Fresh Juice', 'Freshly squeezed orange juice', 99.00, 'BEVERAGE', 'https://images.unsplash.com/photo-1613478223719-2ab802602423?w=300', 3);