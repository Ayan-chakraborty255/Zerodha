package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Holding;
import com.example.demo.model.User;
import com.example.demo.repository.HoldingsRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JwtService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/holdings")
@RestController
public class HoldingsController {

    private final HoldingsRepository repo;
    private final UserRepository userRepo;
    private final JwtService jwtService;

    @GetMapping("/allHoldings")
    public ResponseEntity<?> getAllHoldings(@CookieValue(name = "authToken", required = false) String token) {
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

        List<Holding> holdings = repo.findByUserId(user.getId());

    
        double totalInvestment = 0;
        double currentValue = 0;
        for (Holding h : holdings) {
            int qty = h.getQty() == null ? 0 : h.getQty();
            double avg = h.getAvg() == null ? 0.0 : h.getAvg();
            double price = h.getPrice() == null ? 0.0 : h.getPrice();

            totalInvestment += avg * qty;
            currentValue += price * qty;
            h.setUser(null);
        }

        double profit = currentValue - totalInvestment;
        double profitPercentage = (totalInvestment == 0 ? 0 : (profit / totalInvestment) * 100);

        return ResponseEntity.ok(Map.of(
            "holdings", holdings,
            "totalInvestment", totalInvestment,
            "currentValue", currentValue,
            "profit", profit,
            "profitPercentage", profitPercentage
        ));
    }
    @GetMapping("/quantity")
    public ResponseEntity<?> getHoldingQuantity(
            @RequestParam String name,
            @CookieValue(name = "authToken", required = false) String token
    ) {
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

        return repo.findByUserAndName(user, name)
                .map(holding -> ResponseEntity.ok(holding.getQty()))
                .orElse(ResponseEntity.ok(0));
    }
}
