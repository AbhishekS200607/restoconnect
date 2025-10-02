package com.restoconnect.repository;

import com.restoconnect.model.RestaurantTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    java.util.Optional<RestaurantTable> findByTableNumber(Integer tableNumber);
}