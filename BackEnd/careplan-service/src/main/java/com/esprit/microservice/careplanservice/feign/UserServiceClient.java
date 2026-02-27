package com.esprit.microservice.careplanservice.feign;

import com.esprit.microservice.careplanservice.dto.ApiResponse;
import com.esprit.microservice.careplanservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", path = "/api/users")
public interface UserServiceClient {

    @GetMapping("/{id}")
    ApiResponse<UserDto> getUserById(@PathVariable("id") String id);

    @GetMapping("/username/{username}")
    ApiResponse<UserDto> getUserByUsername(@PathVariable("username") String username);
}