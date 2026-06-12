package com.example.ecommerceauth.config;

import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(2)
public class MasterUserSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String masterEmail;
    private final String masterPassword;

    public MasterUserSeeder(UserRepository userRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.master.email:}") String masterEmail,
                            @Value("${app.master.password:}") String masterPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.masterEmail = masterEmail;
        this.masterPassword = masterPassword;
    }

    @Override
    public void run(String... args) {
        if (masterEmail.isBlank() || masterPassword.isBlank()) {
            return;
        }

        if (userRepository.findByEmail(masterEmail).isPresent()) {
            return;
        }

        User master = new User();
        master.setEmail(masterEmail);
        master.setPassword(passwordEncoder.encode(masterPassword));
        master.setRole("MASTER");

        userRepository.save(master);
    }
}
