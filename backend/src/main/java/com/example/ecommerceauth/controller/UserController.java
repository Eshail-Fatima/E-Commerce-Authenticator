package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.dto.UserProfileResponse;
import com.example.ecommerceauth.dto.UserSummaryResponse;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.UserRepository;
import com.example.ecommerceauth.service.UserDeletionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final UserDeletionService userDeletionService;

    public UserController(UserRepository userRepository,
                          UserDeletionService userDeletionService) {
        this.userRepository = userRepository;
        this.userDeletionService = userDeletionService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> myProfile(Authentication authentication) {

        String email = authentication.getName();

        return userRepository
                .findByEmail(email)
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(
                        new UserProfileResponse(
                                user.getId(),
                                user.getEmail(),
                                user.getRole()
                        )
                ))
                .orElseGet(() -> ResponseEntity.badRequest()
                        .body("User not found"));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('MASTER')")
    public ResponseEntity<?> allUsers() {

        List<UserSummaryResponse> users = userRepository.findAll().stream()
                .filter(user -> !"MASTER".equalsIgnoreCase(user.getRole()))
                .sorted(Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(user -> new UserSummaryResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getRole(),
                        user.getCreatedAt()
                ))
                .toList();

        long userCount = users.stream().filter(u -> "USER".equalsIgnoreCase(u.getRole())).count();
        long adminCount = users.stream().filter(u -> "ADMIN".equalsIgnoreCase(u.getRole())).count();

        Map<String, Object> response = new HashMap<>();
        response.put("users", users);
        response.put("total", users.size());
        response.put("userCount", userCount);
        response.put("adminCount", adminCount);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    public long totalUsers() {
        return userRepository.count();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MASTER')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userDeletionService.deleteUser(id);
            return ResponseEntity.ok("User deleted. IDs will restart from 1 when a table is empty.");
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}
