package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Shop;
import com.example.ecommerceauth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopRepository extends JpaRepository<Shop, Long> {

    Optional<Shop> findByOwner(User owner);

    Optional<Shop> findByOwnerId(Long ownerId);

    boolean existsByNameIgnoreCase(String name);
}
