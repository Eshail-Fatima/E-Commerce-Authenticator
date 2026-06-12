package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Cart;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    List<Cart> findByUser(User user);

    Optional<Cart> findByUserAndProduct(User user, Product product);
}
