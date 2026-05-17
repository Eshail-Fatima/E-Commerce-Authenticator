package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.dto.CartRequest;
import com.example.ecommerceauth.entity.Cart;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.CartRepository;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartRepository cartRepository;

    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartController(
            CartRepository cartRepository,
            UserRepository userRepository,
            ProductRepository productRepository
    ) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(

            @RequestBody CartRequest request,
            Authentication authentication

    ) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        Product product = productRepository
                .findById(request.getProductId())
                .orElseThrow();

        Cart cart = new Cart();

        cart.setUser(user);
        cart.setProduct(product);
        cart.setQuantity(request.getQuantity());

        cartRepository.save(cart);

        return ResponseEntity.ok("Added To Cart");
    }

    @GetMapping
    public ResponseEntity<?> getMyCart(
            Authentication authentication
    ) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow();

        return ResponseEntity.ok(
                cartRepository.findByUser(user)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeCartItem(
            @PathVariable Long id
    ) {

        cartRepository.deleteById(id);

        return ResponseEntity.ok("Item Removed");
    }
}