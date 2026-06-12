package com.example.ecommerceauth.entity;

public enum OrderStatus {
    PENDING,
    PLACED,
    /** @deprecated Legacy DB value — use {@link #SHIPPED} */
    SHIPPING,
    SHIPPED,
    DELIVERED,
    CANCELLED
}