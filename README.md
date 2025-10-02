# RestoConnect - Restaurant Management System

A comprehensive full-stack restaurant management system built with Spring Boot and modern web technologies.

## Features

### User Features
- **Authentication**: Secure login/registration system
- **Table Booking**: Interactive table selection and booking
- **Menu Browsing**: Browse menu items by category with images
- **Order Placement**: Add items to cart and place orders
- **Real-time Tracking**: Live order status updates with timer
- **Feedback System**: Submit ratings and comments

### Chef Features
- **Kitchen Dashboard**: Real-time order management interface
- **Order Processing**: Move orders through cooking stages
- **Timer Tracking**: Monitor order preparation times
- **Live Notifications**: Instant alerts for new orders

### Admin Features
- **Dashboard Analytics**: Key metrics and revenue tracking
- **User Management**: Full CRUD operations for users
- **Table Management**: Manage restaurant tables and capacity
- **Menu Management**: Add, edit, and remove menu items
- **Order Monitoring**: View all orders and their status
- **Feedback Review**: Monitor customer satisfaction

## Technology Stack

### Backend
- **Java 21** with **Spring Boot 3.2**
- **Spring Security** with JWT authentication
- **Spring Data JPA** for database operations
- **WebSocket** with STOMP for real-time communication
- **MySQL** database
- **Maven** for dependency management

### Frontend
- **HTML5, CSS3, JavaScript (ES6+)**
- **Tailwind CSS** for styling
- **Lucide Icons** for UI icons
- **SockJS & STOMP** for WebSocket communication
- **Inter Font** from Google Fonts

## Prerequisites

- Java 21 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher
- Modern web browser

## Installation & Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd restoconnect-backend
```

### 2. Database Setup
1. Install MySQL and create a database:
```sql
CREATE DATABASE restoconnect;
```

2. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build and Run
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Initialize Sample Data (Optional)
Run the SQL script in `database_init.sql` to populate the database with sample data.

## Default Login Credentials

### Admin
- Email: `admin@restoconnect.com`
- Password: `password123`

### Chef
- Email: `chef@restoconnect.com`
- Password: `password123`

### User
- Email: `john@example.com`
- Password: `password123`

## Application URLs

- **User Interface**: `http://localhost:8080/user.html`
- **Chef Dashboard**: `http://localhost:8080/chef.html`
- **Admin Panel**: `http://localhost:8080/admin.html`

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### User APIs
- `GET /api/tables` - Get all tables
- `POST /api/bookings` - Book a table
- `GET /api/menu` - Get menu items
- `POST /api/orders` - Place an order
- `GET /api/orders/{id}` - Get order details
- `POST /api/feedback` - Submit feedback

### Chef APIs
- `GET /api/chef/orders` - Get active orders
- `PUT /api/chef/orders/{id}/status` - Update order status

### Admin APIs
- `GET /api/admin/dashboard` - Dashboard metrics
- `GET|POST|PUT|DELETE /api/admin/users` - User management
- `GET|POST|PUT|DELETE /api/admin/tables` - Table management
- `GET|POST|PUT|DELETE /api/admin/menu` - Menu management
- `GET /api/admin/orders` - All orders
- `GET /api/admin/feedback` - All feedback

## Real-time Features

The application uses WebSocket connections for real-time updates:

- **New Orders**: Chefs receive instant notifications when orders are placed
- **Order Status**: Users get live updates on their order progress
- **Kitchen Updates**: Real-time order status changes in the chef dashboard

## Database Schema

The application uses the following main entities:

- **Users**: Customer, chef, and admin accounts
- **Restaurant Tables**: Table management with capacity and status
- **Menu Items**: Food items with pricing and preparation time
- **Orders**: Customer orders with items and status tracking
- **Order Items**: Individual items within an order
- **Bookings**: Table reservations
- **Feedback**: Customer reviews and ratings

## Security

- JWT-based authentication
- Role-based access control (USER, CHEF, ADMIN)
- Password encryption using BCrypt
- CORS configuration for cross-origin requests

## Development

### Project Structure
```
src/
├── main/
│   ├── java/com/restoconnect/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data transfer objects
│   │   ├── exception/      # Exception handling
│   │   ├── model/          # JPA entities
│   │   ├── repository/     # Data repositories
│   │   ├── security/       # Security configuration
│   │   └── service/        # Business logic
│   └── resources/
│       ├── static/         # Frontend files
│       └── application.properties
```

### Adding New Features

1. **Backend**: Add new controllers, services, and repositories as needed
2. **Frontend**: Modify the HTML files to add new UI components
3. **Database**: Update entity models and repositories for new data requirements

## Troubleshooting

### Common Issues

1. **Database Connection**: Ensure MySQL is running and credentials are correct
2. **Port Conflicts**: Change the server port in `application.properties` if 8080 is occupied
3. **WebSocket Issues**: Check firewall settings for WebSocket connections
4. **JWT Errors**: Verify the JWT secret key in application properties

### Logs
Check application logs for detailed error information:
```bash
mvn spring-boot:run --debug
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For support and questions, please contact the development team or create an issue in the repository.