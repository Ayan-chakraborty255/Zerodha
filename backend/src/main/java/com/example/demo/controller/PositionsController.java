package com.example.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Position;
import com.example.demo.model.User;
import com.example.demo.repository.PositionsRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JwtService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/positions")
public class PositionsController {

    private final PositionsRepository repo;
    private final UserRepository userRepo;
    private final JwtService jwtService;

    @GetMapping("/allPositions")
    public ResponseEntity<?> getAllPositions(@CookieValue(name = "authToken", required = false) String token) {

        if (token == null) {
            return ResponseEntity.status(401).body("Not LoggedIn");
        }

        String email;
        try {
            email = jwtService.extractEmail(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }

        var userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("User not found");
        }
        User user = userOpt.get();

  
        List<Position> positions = repo.findByUserId(user.getId());


        for (Position p : positions) {
            p.setUser(null);
        }

        return ResponseEntity.ok(positions);
    }
}
