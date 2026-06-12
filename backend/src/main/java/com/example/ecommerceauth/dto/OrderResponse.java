package com.example.ecommerceauth.dto;

import com.example.ecommerceauth.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private String productName;
    private int quantity;
    private double totalPrice;
    private OrderStatus status;
}