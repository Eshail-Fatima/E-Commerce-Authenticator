package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.dto.CartRequest;
import com.example.ecommerceauth.entity.Cart;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.CartRepository;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.UserRepository;
import com.example.ecommerceauth.service.IdResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartRepository cartRepository;

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final IdResetService idResetService;

    public CartController(
            CartRepository cartRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            IdResetService idResetService
    ) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.idResetService = idResetService;
    }

    @PostMapping("/add")
    @Transactional
    public ResponseEntity<?> addToCart(

            @Valid @RequestBody CartRequest request,
            Authentication authentication

    ) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("User not found");
        }

        Product product = productRepository
                .findById(request.getProductId())
                .orElse(null);

        if (product == null) {
            return ResponseEntity.badRequest()
                    .body("Product not found");
        }

        Cart cart = cartRepository
                .findByUserAndProduct(user, product)
                .orElseGet(Cart::new);

        int newQuantity = cart.getId() == null
                ? request.getQuantity()
                : cart.getQuantity() + request.getQuantity();

        if (product.getStock() < newQuantity) {
            return ResponseEntity.badRequest()
                    .body("Only " + product.getStock() + " item(s) available");
        }

        cart.setUser(user);
        cart.setProduct(product);
        cart.setQuantity(newQuantity);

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
                .orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("User not found");
        }

        return ResponseEntity.ok(
                cartRepository.findByUser(user)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeCartItem(
            @PathVariable Long id
    ) {

        if (!cartRepository.existsById(id)) {
            return ResponseEntity.badRequest()
                    .body("Cart item not found");
        }

        cartRepository.deleteById(id);
        idResetService.resetAutoIncrement("cart");

        return ResponseEntity.ok("Item Removed");
    }
}
