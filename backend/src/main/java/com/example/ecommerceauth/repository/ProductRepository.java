package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository
        extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String keyword);

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByStockLessThan(int stock);

    List<Product> findByShop(Shop shop);

    List<Product> findByShop_Id(Long shopId);
}