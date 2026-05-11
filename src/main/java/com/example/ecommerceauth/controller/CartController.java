package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.entity.CartItem;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.repository.CartItemRepository;
import com.example.ecommerceauth.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartController(CartItemRepository cartItemRepository,
                          ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    // ADD TO CART
    @PostMapping("/add/{productId}")
    public ResponseEntity<?> addToCart(@PathVariable Long productId,
                                       @RequestParam int quantity,
                                       Authentication authentication) {

        String email = authentication.getName();

        Optional<Product> productOptional = productRepository.findById(productId);

        if (productOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Product Not Found");
        }

        Product product = productOptional.get();

        CartItem cartItem = new CartItem(email, product, quantity);

        cartItemRepository.save(cartItem);

        return ResponseEntity.ok("Added To Cart");
    }

    // VIEW MY CART
    @GetMapping
    public List<CartItem> viewCart(Authentication authentication) {

        String email = authentication.getName();

        return cartItemRepository.findByUserEmail(email);
    }
}