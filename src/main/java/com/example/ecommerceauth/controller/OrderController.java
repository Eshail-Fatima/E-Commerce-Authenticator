package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.entity.Cart;
import com.example.ecommerceauth.entity.Orders;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.CartRepository;
import com.example.ecommerceauth.repository.OrderRepository;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderController(OrderRepository orderRepository,
                           CartRepository cartRepository,
                           ProductRepository productRepository, UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // CHECKOUT
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        List<Cart> carts = cartRepository.findByUser(user);

        if (carts.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Cart is empty");
        }

        for (Cart cart : carts) {

            Product product = cart.getProduct();

            // CHECK STOCK
            if (product.getStock() < cart.getQuantity()) {

                return ResponseEntity.badRequest()
                        .body(product.getName() + " out of stock");
            }

            // REDUCE STOCK
            product.setStock(
                    product.getStock() - cart.getQuantity()
            );

            productRepository.save(product);

            // CREATE ORDER
            Orders order = new Orders(
                    email,
                    product.getName(),
                    cart.getQuantity(),
                    product.getPrice() * cart.getQuantity(),
                    LocalDateTime.now()
            );

            orderRepository.save(order);
        }

        // CLEAR CART
        cartRepository.deleteAll(carts);

        return ResponseEntity.ok("Order placed successfully");
    }
    // VIEW MY ORDERS
    @GetMapping("/my")
    public List<Orders> myOrders(Authentication authentication) {

        String email = authentication.getName();

        return orderRepository.findByUserEmail(email);
    }
}