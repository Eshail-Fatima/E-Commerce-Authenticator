package com.example.ecommerceauth.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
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

    // ================= UPLOAD PRODUCT IMAGE (ADMIN) =================
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadProduct(

            @RequestParam String name,
            @RequestParam String description,
            @RequestParam double price,
            @RequestParam int stock,
            @RequestParam MultipartFile image

    ) throws IOException {

        // CREATE ABSOLUTE PATH
        String uploadPath = System.getProperty("user.dir")
                + File.separator + "uploads";

        File uploadDir = new File(uploadPath);

        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String fileName =
                UUID.randomUUID() + "_" + image.getOriginalFilename();

        File destination = new File(uploadDir, fileName);

        image.transferTo(destination);

        Product product = new Product();

        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);

        product.setImageUrl("/uploads/" + fileName);

        productRepository.save(product);

        return ResponseEntity.ok(product);
    }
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

    // ================= SEARCH PRODUCT =================

    @GetMapping("/search")
    public List<Product> searchProducts(
            @RequestParam String keyword
    ) {

        return productRepository
                .findByNameContainingIgnoreCase(keyword);
    }

    @GetMapping("/category")
    public List<Product> getByCategory(
            @RequestParam String name
    ) {

        return productRepository
                .findByCategoryIgnoreCase(name);
    }

    @GetMapping("/paged")
    public Page<Product> getProductsPaged(

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy

    ) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortBy)
        );

        return productRepository.findAll(pageable);
    }

}