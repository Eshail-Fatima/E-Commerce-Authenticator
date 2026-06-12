package com.example.ecommerceauth.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Shop;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.service.ProductShopService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@Validated
public class ProductController {
    private static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_PRODUCT_SORT_FIELDS = Set.of("id", "name", "category", "price", "stock");

    private final ProductRepository productRepository;
    private final ProductShopService productShopService;
    private final com.example.ecommerceauth.service.IdResetService idResetService;

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    public ProductController(ProductRepository productRepository,
                             ProductShopService productShopService,
                             com.example.ecommerceauth.service.IdResetService idResetService) {
        this.productRepository = productRepository;
        this.productShopService = productShopService;
        this.idResetService = idResetService;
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
    @GetMapping("/shop/{shopId}")
    public List<Product> getProductsByShop(@PathVariable Long shopId) {
        return productRepository.findByShop_Id(shopId);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @GetMapping("/my-shop")
    public ResponseEntity<?> myShopProducts(Authentication authentication) {
        try {
            Shop shop = productShopService.requireAdminShop(authentication);
            return ResponseEntity.ok(productRepository.findByShop(shop));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @PostMapping
    public ResponseEntity<?> addProduct(
            @Valid @RequestBody Product product,
            Authentication authentication
    ) {
        try {
            Shop shop = productShopService.requireAdminShop(authentication);
            product.setShop(shop);
            productRepository.save(product);
            return ResponseEntity.ok("Product Added");
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // ================= UPLOAD PRODUCT IMAGE (ADMIN) =================
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )

    public ResponseEntity<?> uploadProduct(
            Authentication authentication,
            @RequestParam @NotBlank(message = "Name is required") String name,
            @RequestParam @NotBlank(message = "Description is required") String description,
            @RequestParam @NotBlank(message = "Category is required") String category,
            @RequestParam @Positive(message = "Price must be greater than 0") double price,
            @RequestParam @Min(value = 0, message = "Stock cannot be negative") int stock,
            @RequestParam MultipartFile image

    ) throws IOException {

        // CREATE ABSOLUTE PATH
        String uploadPath = System.getProperty("user.dir")
                + File.separator + "uploads";

        File uploadDir = new File(uploadPath);

        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String originalFilename = image.getOriginalFilename();
        if (image.isEmpty() || originalFilename == null || originalFilename.isBlank()) {
            return ResponseEntity.badRequest().body("Image file is required");
        }

        String contentType = image.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body("Only image files are allowed");
        }

        String safeName = originalFilename.replace('\\', '/');
        safeName = safeName.substring(safeName.lastIndexOf('/') + 1);
        String extension = safeName.contains(".")
                ? safeName.substring(safeName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "";

        if (!ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            return ResponseEntity.badRequest().body("Unsupported image type");
        }

        String fileName = UUID.randomUUID() + "." + extension;
        File destination = new File(uploadDir, fileName);

        image.transferTo(destination);

        Product product = new Product();

        product.setName(name);
        product.setDescription(description);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);

        product.setImageUrl("/uploads/" + fileName);

        Shop shop = productShopService.requireAdminShop(authentication);
        product.setShop(shop);

        productRepository.save(product);

        return ResponseEntity.ok(product);
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product updatedProduct,
            Authentication authentication
    ) {
        Optional<Product> optionalProduct =
                productRepository.findById(id);
        if (optionalProduct.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Product Not Found");
        }
        Product product = optionalProduct.get();
        try {
            productShopService.verifyProductOwnership(product, productShopService.requireAdminShop(authentication));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setCategory(updatedProduct.getCategory());
        product.setPrice(updatedProduct.getPrice());
        product.setStock(updatedProduct.getStock());
        product.setImageUrl(updatedProduct.getImageUrl());
        productRepository.save(product);
        return ResponseEntity.ok("Product Updated");
    }
    // ================= DELETE PRODUCT (ADMIN) =================
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id,
            Authentication authentication
    ) {
        Optional<Product> optionalProduct = productRepository.findById(id);
        if (optionalProduct.isEmpty()) {
            return ResponseEntity.badRequest().body("Product Not Found");
        }
        try {
            productShopService.verifyProductOwnership(
                    optionalProduct.get(),
                    productShopService.requireAdminShop(authentication)
            );
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
        productRepository.deleteById(id);

        entityManager.flush();
        idResetService.resequenceTable("products", "id", java.util.List.of(
                new com.example.ecommerceauth.service.IdResetService.ForeignKeyRef("cart", "product_id"),
                new com.example.ecommerceauth.service.IdResetService.ForeignKeyRef("wishlist", "product_id"),
                new com.example.ecommerceauth.service.IdResetService.ForeignKeyRef("review", "product_id"),
                new com.example.ecommerceauth.service.IdResetService.ForeignKeyRef("order_items", "product_id")
        ));
        entityManager.clear();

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

    @GetMapping("/category/{category}")
    public List<Product> getByCategory(
            @PathVariable String category
    ) {

        return productRepository
                .findByCategoryIgnoreCase(category);
    }

    @GetMapping("/paged")
    public Page<Product> getProductsPaged(

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy

    ) {
        String safeSortBy = ALLOWED_PRODUCT_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                safeSize,
                Sort.by(safeSortBy)
        );
        return productRepository.findAll(pageable);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @GetMapping("/low-stock")
    public List<Product> lowStockProducts() {
        return productRepository.findByStockLessThan(5);
    }


    // TOTAL PRODUCTS
    @GetMapping("/count")
    public long totalProducts() {
        return productRepository.count();
    }
}
