package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    List<Review> findByProduct(Product product);

    List<Review> findByUserEmail(String userEmail);
}