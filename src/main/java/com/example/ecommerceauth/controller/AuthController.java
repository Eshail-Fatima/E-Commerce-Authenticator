package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.dto.LoginRequest;
import com.example.ecommerceauth.dto.RegisterRequest;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.UserRepository;
import com.example.ecommerceauth.config.JwtUtil;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // ================= REGISTER =================

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        Optional<User> existingUser =
                userRepository.findByEmail(request.getEmail());

        if (existingUser.isPresent()) {
            return ResponseEntity.badRequest()
                    .body("Email already exists");
        }

        User user = new User();

        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // default role
        user.setRole("USER");

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }

    // ================= LOGIN =================

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        System.out.println("LOGIN API CALLED");

        Optional<User> optionalUser =
                userRepository.findByEmail(request.getEmail());

        if (optionalUser.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("User not found");
        }

        User user = optionalUser.get();

        System.out.println("DATABASE PASSWORD = " + user.getPassword());
        System.out.println("ENTERED PASSWORD = " + request.getPassword());

        boolean passwordMatch = passwordEncoder.matches(
                request.getPassword(),
                user.getPassword()
        );

        System.out.println("LOGIN RESULT = " + passwordMatch);

        if (!passwordMatch) {
            return ResponseEntity.badRequest()
                    .body("Invalid password");
        }

        // generate token with role
        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole()
        );

        System.out.println("TOKEN = " + token);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);

        return ResponseEntity.ok(response);
    }

    // ================= PROFILE =================

    @GetMapping("/profile")
    public ResponseEntity<?> profile(Principal principal) {

        if (principal == null) {
            return ResponseEntity.status(401)
                    .body("Unauthorized");
        }

        return ResponseEntity.ok(
                "Welcome " + principal.getName()
        );
    }

    // ================= ADMIN TEST =================

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> adminOnly() {

        return ResponseEntity.ok(
                "Welcome Admin"
        );
    }

    @GetMapping("/my")
    public String myOrders(Authentication authentication) {
        return "Welcome " + authentication.getName();
    }
}