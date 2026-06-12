package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
