package com.example.ecommerceauth.repository;

import com.example.ecommerceauth.entity.Orders;
import com.example.ecommerceauth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Orders, Long> {

    List<Orders> findByUserEmail(String email);

    List<Orders> findByUser(User users);
}