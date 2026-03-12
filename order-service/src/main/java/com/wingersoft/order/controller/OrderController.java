package com.wingersoft.order.controller;

import com.wingersoft.order.model.Order;
import com.wingersoft.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {


    @Autowired
    private OrderRepository orderRepository;

    @GetMapping
    public ResponseEntity<List<Order>> getOrders(@RequestHeader("X-User-ID") String userId,
                                                 @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        // Check if admin (from roles header)
        if (roles != null && roles.contains("admin")) {
            // Admin sees all orders
            return ResponseEntity.ok(orderRepository.findAll());
        } else {
            // Regular users see only their orders
            return ResponseEntity.ok(orderRepository.findByUserId(userId));
        }
    }

//    @GetMapping("/{id}")
//    public ResponseEntity<Order> getOrder(@PathVariable String id,
//                                          @RequestHeader("X-User-ID") String userId,
//                                          @RequestHeader(value = "X-User-Roles", required = false) String roles) {
//        return orderRepository.findById(id)
//                .map(order -> {
//                    if ((roles != null && roles.contains("admin")) || order.getUserId().equals(userId)) {
//                        return ResponseEntity.ok(order);
//                    } else {
//                        return ResponseEntity.<Order>status(403).build();
//                    }
//                })
//                .orElse(ResponseEntity.notFound().build());
//
//
//    }


    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order,
                                             @RequestHeader("X-User-ID") String userId,
                                             @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        // Check if user can create orders (premium or admin)
        if (roles == null || (!roles.contains("premium") && !roles.contains("admin"))) {
            return ResponseEntity.status(403).build();
        }

        order.setUserId(userId);
        return ResponseEntity.ok(orderRepository.save(order));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id,
                                            @RequestHeader("X-User-ID") String userId,
                                            @RequestHeader(value = "X-User-Roles", required = false) String roles) {
        // Only admins can delete orders
        if (roles == null || !roles.contains("admin")) {
            return ResponseEntity.status(403).build();
        }

        return orderRepository.findById(id)
                .map(order -> {
                    orderRepository.delete(order);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
