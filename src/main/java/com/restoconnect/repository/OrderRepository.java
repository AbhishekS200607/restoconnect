package com.restoconnect.repository;

import com.restoconnect.model.Order;
import com.restoconnect.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatusIn(List<Order.Status> statuses);
    List<Order> findByUser(User user);
    
    @Query("SELECT o FROM Order o WHERE o.orderTime >= :startOfDay")
    List<Order> findTodaysOrders(LocalDateTime startOfDay);
}