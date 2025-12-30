package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Order;

public interface OrdersRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByUser_Id(Long userId);
    List<Order> findAllByMode(String mode);
    
}
