// src/main/java/com/example/demo/controller/OrdersController.java
package com.example.demo.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Holding;
import com.example.demo.model.Order;
import com.example.demo.model.OrderStatus;
import com.example.demo.model.User;
import com.example.demo.repository.HoldingsRepository;
import com.example.demo.repository.OrdersRepository;
import com.example.demo.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestMapping("/api/orders")
@RestController
public class OrdersController {

    private final OrdersRepository repo;
    private final UserRepository userRepository; 
    private final HoldingsRepository holdingsRepository;


    @PostMapping("/newOrder")
    public ResponseEntity<Order> addToDataBase(@RequestBody OrderRequest req) {
        Order order = new Order();
        order.setName(req.getName());
        order.setQty(req.getQty());
        order.setPrice(req.getPrice() == null ? 0.0 : req.getPrice());
        order.setMode(req.getMode());

        if (req.getUserId() != null) {
            Optional<User> u = userRepository.findById(req.getUserId());
            u.ifPresent(order::setUser);
        }
        order.setStatus(OrderStatus.PENDING);
        Order saved = repo.save(order);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/allOrders")
    public List<Order> getAllOrders() {
        return repo.findAll();
    }


    @GetMapping("/user/{id}")
    public List<Order> getOrdersForUser(@PathVariable Long id) {
        return repo.findAllByUser_Id(id);
    }
    
    
    @PostMapping("/process/{orderId}")
    @Transactional
    public ResponseEntity<String> processOrder(@PathVariable Long orderId) {

        Order order = repo.findById(orderId)
            .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            return ResponseEntity.badRequest()
                .body("Order already processed");
        }

        if (Math.random() >= 0.7) {
            order.setStatus(OrderStatus.FAILED);
            repo.save(order);
            return ResponseEntity.ok("Order failed");
        }

        order.setStatus(OrderStatus.SUCCESSFUL);

        User user = order.getUser();

      
        if ("buy".equalsIgnoreCase(order.getMode())) {

            double buyAmount = order.getQty() * order.getPrice();

            if (user.getFunds() < buyAmount) {
                throw new RuntimeException("Insufficient funds");
            }

            Holding holding = holdingsRepository
                .findByUserAndName(user, order.getName())
                .orElse(new Holding());

            holding.setUser(user);
            holding.setName(order.getName());

            int oldQty = holding.getQty() == null ? 0 : holding.getQty();
            double oldAvg = holding.getAvg() == null ? 0.0 : holding.getAvg();

            int buyQty = order.getQty();
            double buyPrice = order.getPrice();

            int newQty = oldQty + buyQty;
            double totalCost = (oldQty * oldAvg) + (buyQty * buyPrice);
            double newAvg = totalCost / newQty;

            holding.setQty(newQty);
            holding.setAvg(newAvg);

            user.setFunds(user.getFunds() - buyAmount);

            holdingsRepository.save(holding);
            userRepository.save(user);
        }

       
        else if ("sell".equalsIgnoreCase(order.getMode())) {

            Holding holding = holdingsRepository
                .findByUserAndName(user, order.getName())
                .orElseThrow(() -> new RuntimeException("No holdings to sell"));

            int oldQty = holding.getQty();
            int sellQty = order.getQty();

            if (sellQty > oldQty) {
                throw new RuntimeException("Insufficient quantity");
            }

            int remainingQty = oldQty - sellQty;

            if (remainingQty == 0) {
                holdingsRepository.delete(holding);
            } else {
                holding.setQty(remainingQty);
                holdingsRepository.save(holding);
            }

            double sellAmount = sellQty * order.getPrice();
            user.setFunds(user.getFunds() + sellAmount);
            userRepository.save(user);
        }

        repo.save(order);

        return ResponseEntity.ok(
            "Order processed with status: " + order.getStatus()
        );
    }






    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private static class OrderRequest {
        private String name;
        private Integer qty;
        private Double price;
        private String mode;
        private Long userId; // optional
    }
}
