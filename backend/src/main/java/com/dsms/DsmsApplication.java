package com.dsms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Digital Scholarship Management System (DSMS) backend.
 * Bootstraps the Spring Boot application context.
 */
@SpringBootApplication
public class DsmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(DsmsApplication.class, args);
    }
}
