package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.entity.CartItem;
import com.example.ecommerceauth.entity.Orders;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.repository.CartItemRepository;
import com.example.ecommerceauth.repository.OrderRepository;
import com.example.ecommerceauth.repository.ProductRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public OrderController(OrderRepository orderRepository,
                           CartItemRepository cartItemRepository,
                           ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    // CHECKOUT
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(Authentication authentication) {

        String email = authentication.getName();

        List<CartItem> cartItems =
                cartItemRepository.findByUserEmail(email);

        if (cartItems.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Cart is empty");
        }

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            // CHECK STOCK
            if (product.getStock() < cartItem.getQuantity()) {

                return ResponseEntity.badRequest()
                        .body(product.getName() + " out of stock");
            }

            // REDUCE STOCK
            product.setStock(
                    product.getStock() - cartItem.getQuantity()
            );

            productRepository.save(product);

            // CREATE ORDER
            Orders order = new Orders(
                    email,
                    product.getName(),
                    cartItem.getQuantity(),
                    product.getPrice() * cartItem.getQuantity(),
                    LocalDateTime.now()
            );

            orderRepository.save(order);
        }

        // CLEAR CART
        cartItemRepository.deleteAll(cartItems);

        return ResponseEntity.ok("Order placed successfully");
    }

    // VIEW MY ORDERS
    @GetMapping("/my")
    public List<Orders> myOrders(Authentication authentication) {

        String email = authentication.getName();

        return orderRepository.findByUserEmail(email);
    }
}