package com.example.bookmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for Book Manager
 * 
 * @SpringBootApplication annotation combines:
 * - @Configuration: Tags the class as a source of bean definitions
 * - @EnableAutoConfiguration: Tells Spring Boot to start adding beans based on classpath settings
 * - @ComponentScan: Tells Spring to look for other components in the com.example.bookmanager package
 */
@SpringBootApplication
public class BookManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookManagerApplication.class, args);
        System.out.println("Book Manager Application started successfully!");
        System.out.println("Access the application at: http://localhost:8080");
        System.out.println("Access H2 Database Console at: http://localhost:8080/h2-console");
    }
}