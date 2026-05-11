package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}