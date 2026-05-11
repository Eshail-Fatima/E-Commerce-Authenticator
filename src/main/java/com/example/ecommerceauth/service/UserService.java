package com.example.ecommerceauth.service;

import com.example.ecommerceauth.config.JwtUtil;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private String role = "USER";

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // REGISTER USER
    public String register(User user) {

        // Check if email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return "Email Already Exists!";
        }

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        // Save user
        userRepository.save(user);

        return "User Registered Successfully!";
    }

    // LOGIN USER
    public String login(User user) {

        System.out.println("LOGIN API CALLED");

        User existingUser = userRepository.findByEmail(user.getEmail())
                .orElse(null);

        // Check email
        if (existingUser == null) {
            return "Invalid Email or Password";
        }

        System.out.println("DATABASE PASSWORD = " + existingUser.getPassword());
        System.out.println("ENTERED PASSWORD = " + user.getPassword());

        // Compare passwords
        boolean match = passwordEncoder.matches(
                user.getPassword(),
                existingUser.getPassword()
        );

        System.out.println("LOGIN RESULT = " + match);

        if (match) {

            // Generate JWT token
            String token = jwtUtil.generateToken(
                    existingUser.getEmail(),
                    existingUser.getRole()
            );
            return token;
        }

        return "Invalid Email or Password";
    }
}