package com.example.ecommerceauth.config;

import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@Order(0)
public class UserCreatedAtBackfill implements CommandLineRunner {

    private final UserRepository userRepository;

    public UserCreatedAtBackfill(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (User user : userRepository.findAll()) {
            if (user.getCreatedAt() == null) {
                user.setCreatedAt(LocalDateTime.now());
                userRepository.save(user);
            }
        }
    }
}
