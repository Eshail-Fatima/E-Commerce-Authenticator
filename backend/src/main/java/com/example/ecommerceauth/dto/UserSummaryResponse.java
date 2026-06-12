package com.example.ecommerceauth.dto;

import java.time.LocalDateTime;

public class UserSummaryResponse {

    private Long id;
    private String email;
    private String role;
    private LocalDateTime registeredAt;

    public UserSummaryResponse(Long id, String email, String role, LocalDateTime registeredAt) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.registeredAt = registeredAt;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
}
