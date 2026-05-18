package com.shopnex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ShopNex - Production-style E-Commerce REST API
 * Entry point for the Spring Boot application.
 */
@SpringBootApplication
public class ShopNexApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopNexApplication.class, args);
        System.out.println("==============================================");
        System.out.println("   ShopNex API is running on port 8080");
        System.out.println("   H2 Console: http://localhost:8080/h2-console");
        System.out.println("==============================================");
    }
}
