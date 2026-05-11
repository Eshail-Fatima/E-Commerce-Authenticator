package com.example.ecommerceauth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("com.example.ecommerceauth.entity")
@EnableJpaRepositories("com.example.ecommerceauth.repository")
public class EcommerceAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommerceAuthApplication.class, args);
    }
}
