package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Cart;
import com.example.ecommerceauth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByUser(User user);
}