package com.example.micro.order_service.service;


import com.example.micro.order_service.client.UserClient;
import com.example.micro.order_service.entity.Order;
import com.example.micro.order_service.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserClient userClient;

    private static final String ORDER_SERVICE = "orderService";

    public Map<String, Object> getOrderWithUser(Long orderId) {
        Map<String, Object> response = new HashMap<>();

        Optional<Order> orderOptional = orderRepository.findById(orderId);

        if (orderOptional.isEmpty()) {
            response.put("message", "Order not found with ID: " + orderId);
            return response;
        }

        Order order = orderOptional.get();

        // Call User Service using Feign and Circuit Breaker
        Object userDetails = getUserDetails(order.getUserId());

        response.put("order", order);
        response.put("user", userDetails);
        return response;
    }
    public Order createOrder(Order order) {
        orderRepository.save(order);
        return order;
    }


    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ✅ Circuit Breaker applied here
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserDetailsFallback")
    public Object getUserDetails(Long userId) {
        return userClient.getUserById(userId);
    }

    // ✅ Fallback method — runs when user service is down
    public Object getUserDetailsFallback(Long userId, Throwable throwable) {
        Map<String, Object> fallbackResponse = new HashMap<>();
        fallbackResponse.put("message", "⚠️ User Service is currently unavailable. Please try again later.");
        fallbackResponse.put("userId", userId);
        fallbackResponse.put("error", throwable.getMessage());
        return fallbackResponse;
    }
}

