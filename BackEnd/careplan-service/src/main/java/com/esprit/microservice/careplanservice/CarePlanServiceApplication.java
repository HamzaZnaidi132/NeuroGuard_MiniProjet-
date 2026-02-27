package com.esprit.microservice.careplanservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class CarePlanServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarePlanServiceApplication.class, args);
    }
}