package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.dto.WishlistRequest;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Wishlist;

import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.WishlistRepository;
import com.example.ecommerceauth.service.IdResetService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wishlist")
public class WishlistController {

    private final WishlistRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final IdResetService idResetService;

    public WishlistController(
            WishlistRepository wishlistRepository,
            ProductRepository productRepository,
            IdResetService idResetService
    ) {
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
        this.idResetService = idResetService;
    }

    // ADD TO WISHLIST
    @PostMapping
    public ResponseEntity<?> addWishlist(

            @Valid @RequestBody WishlistRequest request,
            Authentication authentication

    ) {

        String email = authentication.getName();

        Product product = productRepository
                .findById(request.getProductId())
                .orElse(null);

        if (product == null) {
            return ResponseEntity.badRequest()
                    .body("Product not found");
        }

        if (wishlistRepository.existsByUserEmailAndProduct(email, product)) {
            return ResponseEntity.ok("Product is already in your wishlist");
        }

        Wishlist wishlist = new Wishlist();

        wishlist.setUserEmail(email);
        wishlist.setProduct(product);

        wishlistRepository.save(wishlist);

        return ResponseEntity.ok("Added To Wishlist");
    }

    // GET MY WISHLIST
    @GetMapping
    public List<Wishlist> myWishlist(
            Authentication authentication
    ) {

        String email = authentication.getName();

        return wishlistRepository.findByUserEmail(email);
    }

    // REMOVE WISHLIST ITEM
    @DeleteMapping("/{id}")
    public ResponseEntity<?> removeWishlist(
            @PathVariable Long id
    ) {

        if (!wishlistRepository.existsById(id)) {
            return ResponseEntity.badRequest()
                    .body("Wishlist item not found");
        }

        wishlistRepository.deleteById(id);
        idResetService.resetAutoIncrement("wishlist");

        return ResponseEntity.ok("Wishlist Item Removed");
    }
}
