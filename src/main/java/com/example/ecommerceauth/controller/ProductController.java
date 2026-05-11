package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.repository.ProductRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ================= GET ALL PRODUCTS =================

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // ================= GET PRODUCT BY ID =================

    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {

        Optional<Product> product =
                productRepository.findById(id);

        if (product.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Product Not Found");
        }

        return ResponseEntity.ok(product.get());
    }

    // ================= ADD PRODUCT (ADMIN) =================

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> addProduct(
            @RequestBody Product product
    ) {

        productRepository.save(product);

        return ResponseEntity.ok("Product Added");
    }

    // ================= UPDATE PRODUCT (ADMIN) =================

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody Product updatedProduct
    ) {

        Optional<Product> optionalProduct =
                productRepository.findById(id);

        if (optionalProduct.isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Product Not Found");
        }

        Product product = optionalProduct.get();

        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setStock(updatedProduct.getStock());

        productRepository.save(product);

        return ResponseEntity.ok("Product Updated");
    }

    // ================= DELETE PRODUCT (ADMIN) =================

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id
    ) {

        if (!productRepository.existsById(id)) {

            return ResponseEntity.badRequest()
                    .body("Product Not Found");
        }

        productRepository.deleteById(id);

        return ResponseEntity.ok("Product Deleted");
    }
}