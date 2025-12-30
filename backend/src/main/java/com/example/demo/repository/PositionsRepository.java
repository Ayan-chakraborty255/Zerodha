package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;


import com.example.demo.model.Position;
import com.example.demo.model.User;

public interface PositionsRepository extends JpaRepository<Position,Long>{
	List<Position> findByUser(User user);
    List<Position> findByUserId(Long userId);
}
