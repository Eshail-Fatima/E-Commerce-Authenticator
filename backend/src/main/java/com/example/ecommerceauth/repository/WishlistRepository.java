package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WishlistRepository
        extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByUserEmail(String userEmail);

    boolean existsByUserEmailAndProduct(String userEmail, Product product);
}