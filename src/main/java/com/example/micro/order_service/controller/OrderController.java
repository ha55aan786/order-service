package com.example.micro.order_service.controller;


import com.example.micro.order_service.client.UserClient;
import com.example.micro.order_service.entity.Order;
import com.example.micro.order_service.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserClient userClient;

    public OrderController(OrderService orderService, UserClient userClient) {
        this.orderService = orderService;
        this.userClient = userClient;
    }

    @PostMapping
    public Order createOrder(@RequestBody Order order) {
        return orderService.createOrder(order);
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }


    // ✅ Get order by ID
//    @GetMapping("/{id}")
//    public Map<String, Object> getOrderById(@PathVariable Long id) {
//        Map<String, Object> response = new HashMap<>();
//
//        Order order = orderService.getOrderWithUser(id);
//        if (order == null) {
//            response.put("message", "❌ Order not found with ID: " + id);
//            return response;
//        }
//
//        // Fetch user details using Feign + Circuit Breaker
//        Object userDetails = orderService.getUserDetails(order.getUserId());
//
//        response.put("order", order);
//        response.put("userDetails", userDetails);
//
//        return response;
//    }
    @GetMapping("/{id}")
    public Object getOrderDetails(@PathVariable Long id) {
        Optional<Order> order = orderService.getOrderById(id);
        if (order.isEmpty()) {
            return Map.of("message", "Order not found");
        }

        Object userDetails = orderService.getUserDetails(order.get().getUserId());
        return Map.of("order", order, "userDetails", userDetails);
    }

}

