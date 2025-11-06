package com.example.micro.order_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//@FeignClient (name = "user-service", url = "http://localhost:8081") // hard code approach
@FeignClient (name = "user-service") //dynamic code approach
public interface UserClient {

    @GetMapping("/users/{id}")
    Object getUserById(@PathVariable("id") Long id);
}
