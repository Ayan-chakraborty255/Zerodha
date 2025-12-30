package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Holding;
import com.example.demo.model.User;

@Repository
public interface HoldingsRepository extends JpaRepository<Holding, Long> {


    List<Holding> findByUser(User user);
    Optional<Holding> findByUserAndName(User user, String name);
    List<Holding> findByUserId(Long userId);
}
