package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.dto.ReviewRequest;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Review;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.ReviewRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    public ReviewController(
            ReviewRepository reviewRepository,
            ProductRepository productRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.productRepository = productRepository;
    }

    // ADD REVIEW
    @PostMapping
    public ResponseEntity<?> addReview(

            @RequestBody ReviewRequest request,
            Authentication authentication

    ) {

        String email = authentication.getName();

        Product product = productRepository
                .findById(request.getProductId())
                .orElseThrow();

        Review review = new Review();

        review.setUserEmail(email);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setProduct(product);

        reviewRepository.save(review);

        return ResponseEntity.ok("Review Added");
    }

    // GET PRODUCT REVIEWS
    @GetMapping("/{productId}")
    public List<Review> getReviews(
            @PathVariable Long productId
    ) {

        Product product = productRepository
                .findById(productId)
                .orElseThrow();

        return reviewRepository.findByProduct(product);
    }
}