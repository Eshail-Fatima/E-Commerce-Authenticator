package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Shop;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.ShopRepository;
import com.example.ecommerceauth.repository.UserRepository;
import com.example.ecommerceauth.repository.CartRepository;
import com.example.ecommerceauth.repository.WishlistRepository;
import com.example.ecommerceauth.repository.OrderRepository;
import com.example.ecommerceauth.repository.OrderItemRepository;
import com.example.ecommerceauth.repository.ReviewRepository;
import com.example.ecommerceauth.service.IdResetService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/master-admin")
public class MasterAdminController {

    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;
    private final WishlistRepository wishlistRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ReviewRepository reviewRepository;
    private final IdResetService idResetService;
    private final JdbcTemplate jdbcTemplate;
    private final boolean resetEnabled;

    @PersistenceContext
    private EntityManager entityManager;

    public MasterAdminController(UserRepository userRepository,
                                 ShopRepository shopRepository,
                                 ProductRepository productRepository,
                                 CartRepository cartRepository,
                                 WishlistRepository wishlistRepository,
                                 OrderRepository orderRepository,
                                 OrderItemRepository orderItemRepository,
                                  ReviewRepository reviewRepository,
                                  IdResetService idResetService,
                                  JdbcTemplate jdbcTemplate,
                                  @Value("${app.data.reset-enabled:false}") boolean resetEnabled) {
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
        this.wishlistRepository = wishlistRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.reviewRepository = reviewRepository;
        this.idResetService = idResetService;
        this.jdbcTemplate = jdbcTemplate;
        this.resetEnabled = resetEnabled;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('MASTER')")
    public ResponseEntity<?> getDashboard() {
        long totalUsers = userRepository.count() - 1;
        long activeShops = shopRepository.findAll().stream()
                .filter(s -> "ACTIVE".equals(s.getStatus())).count();
        long totalProducts = productRepository.count();
        long admins = userRepository.findAll().stream()
                .filter(u -> "ADMIN".equalsIgnoreCase(u.getRole())).count();
        long developers = userRepository.findAll().stream()
                .filter(u -> "DEVELOPER".equalsIgnoreCase(u.getRole())).count();

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalUsers", totalUsers);
        dashboard.put("activeShops", activeShops);
        dashboard.put("totalProducts", totalProducts);
        dashboard.put("admins", admins);
        dashboard.put("developers", developers);
        return ResponseEntity.ok(dashboard);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('MASTER')")
    public ResponseEntity<?> getAllUsers() {
        List<Map<String, Object>> users = userRepository.findAll().stream()
                .filter(u -> !"MASTER".equalsIgnoreCase(u.getRole()))
                .map(u -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", u.getId());
                    map.put("email", u.getEmail());
                    map.put("role", u.getRole());
                    map.put("status", u.getStatus());
                    map.put("firstName", u.getFirstName());
                    map.put("lastName", u.getLastName());
                    map.put("phone", u.getPhone());
                    map.put("createdAt", u.getCreatedAt());
                    return map;
                })
                .sorted((a, b) -> ((java.time.LocalDateTime) b.get("createdAt"))
                        .compareTo((java.time.LocalDateTime) a.get("createdAt")))
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('MASTER')")
    @Transactional
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> updates) {
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }

        User user = optionalUser.get();
        if (updates.containsKey("role")) {
            String newRole = updates.get("role").toUpperCase();
            if (!Arrays.asList("USER", "ADMIN", "DEVELOPER").contains(newRole)) {
                return ResponseEntity.badRequest().body("Invalid role");
            }
            user.setRole(newRole);
        }
        if (updates.containsKey("status")) {
            String newStatus = updates.get("status").toUpperCase();
            if (!Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED").contains(newStatus)) {
                return ResponseEntity.badRequest().body("Invalid status");
            }
            user.setStatus(newStatus);
        }
        if (updates.containsKey("firstName")) {
            user.setFirstName(updates.get("firstName"));
        }
        if (updates.containsKey("lastName")) {
            user.setLastName(updates.get("lastName"));
        }
        if (updates.containsKey("phone")) {
            user.setPhone(updates.get("phone"));
        }

        userRepository.save(user);
        return ResponseEntity.ok("User updated successfully");
    }

    @GetMapping("/shops")
    @PreAuthorize("hasRole('MASTER')")
    public ResponseEntity<?> getAllShops() {
        List<Map<String, Object>> shops = shopRepository.findAll().stream()
                .map(s -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", s.getId());
                    map.put("name", s.getName());
                    map.put("category", s.getCategory());
                    map.put("status", s.getStatus());
                    map.put("description", s.getDescription());
                    map.put("createdAt", s.getCreatedAt());
                    if (s.getOwner() != null) {
                        map.put("owner", s.getOwner().getEmail());
                        map.put("ownerId", s.getOwner().getId());
                    }
                    return map;
                })
                .sorted((a, b) -> ((java.time.LocalDateTime) b.get("createdAt"))
                        .compareTo((java.time.LocalDateTime) a.get("createdAt")))
                .collect(Collectors.toList());
        return ResponseEntity.ok(shops);
    }

    @PutMapping("/shops/{id}")
    @PreAuthorize("hasRole('MASTER')")
    @Transactional
    public ResponseEntity<?> updateShop(@PathVariable Long id, @RequestBody Map<String, String> updates) {
        Optional<Shop> optionalShop = shopRepository.findById(id);
        if (optionalShop.isEmpty()) {
            return ResponseEntity.badRequest().body("Shop not found");
        }

        Shop shop = optionalShop.get();
        if (updates.containsKey("status")) {
            String newStatus = updates.get("status").toUpperCase();
            if (!Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED").contains(newStatus)) {
                return ResponseEntity.badRequest().body("Invalid status");
            }
            shop.setStatus(newStatus);
        }
        if (updates.containsKey("name")) {
            shop.setName(updates.get("name"));
        }
        if (updates.containsKey("category")) {
            shop.setCategory(updates.get("category"));
        }
        if (updates.containsKey("description")) {
            shop.setDescription(updates.get("description"));
        }
        if (updates.containsKey("ownerEmail")) {
            String email = updates.get("ownerEmail");
            if (email != null && !email.isBlank()) {
                User newOwner = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User with email " + email + " not found"));

                Optional<Shop> existingShop = shopRepository.findByOwner(newOwner);
                if (existingShop.isPresent() && !existingShop.get().getId().equals(shop.getId())) {
                    return ResponseEntity.badRequest().body("User already owns shop: " + existingShop.get().getName());
                }

                if ("USER".equalsIgnoreCase(newOwner.getRole())) {
                    newOwner.setRole("ADMIN");
                    userRepository.save(newOwner);
                }

                shop.setOwner(newOwner);
            }
        }

        shopRepository.save(shop);
        return ResponseEntity.ok("Shop updated successfully");
    }

    @PostMapping("/shops")
    @PreAuthorize("hasRole('MASTER')")
    @Transactional
    public ResponseEntity<?> createShop(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String category = body.get("category");
        String ownerEmail = body.get("ownerEmail");
        String description = body.get("description");

        if (name == null || name.isBlank()) return ResponseEntity.badRequest().body("Shop name is required");
        if (category == null || category.isBlank()) return ResponseEntity.badRequest().body("Category is required");
        if (ownerEmail == null || ownerEmail.isBlank()) return ResponseEntity.badRequest().body("Owner email is required");

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (shopRepository.findByOwner(owner).isPresent()) {
            return ResponseEntity.badRequest().body("User already owns a shop");
        }

        if (shopRepository.existsByNameIgnoreCase(name)) {
            return ResponseEntity.badRequest().body("Shop name already exists");
        }

        if ("USER".equalsIgnoreCase(owner.getRole())) {
            owner.setRole("ADMIN");
            userRepository.save(owner);
        }

        Shop shop = new Shop();
        shop.setName(name);
        shop.setCategory(category);
        shop.setDescription(description);
        shop.setOwner(owner);
        shop.setStatus("ACTIVE");
        shopRepository.save(shop);

        return ResponseEntity.ok("Shop created successfully");
    }

    @DeleteMapping("/shops/{id}")
    @PreAuthorize("hasRole('MASTER')")
    @Transactional
    public ResponseEntity<?> deleteShop(@PathVariable Long id) {
        Optional<Shop> optionalShop = shopRepository.findById(id);
        if (optionalShop.isEmpty()) {
            return ResponseEntity.badRequest().body("Shop not found");
        }

        Shop shop = optionalShop.get();
        List<Product> products = productRepository.findByShop(shop);
        productRepository.deleteAll(products);
        shopRepository.delete(shop);

        entityManager.flush();

        if (!products.isEmpty()) {
            idResetService.resequenceTable("products", "id", List.of(
                    new IdResetService.ForeignKeyRef("cart", "product_id"),
                    new IdResetService.ForeignKeyRef("wishlist", "product_id"),
                    new IdResetService.ForeignKeyRef("review", "product_id"),
                    new IdResetService.ForeignKeyRef("order_items", "product_id")
            ));
        }

        idResetService.resequenceTable("shop", "id", List.of(
                new IdResetService.ForeignKeyRef("products", "shop_id")
        ));

        entityManager.clear();

        return ResponseEntity.ok("Shop and its products deleted successfully");
    }

    @PostMapping("/reset-data")
    @PreAuthorize("hasRole('MASTER')")
    @Transactional
    public ResponseEntity<?> resetData(@RequestParam(defaultValue = "false") boolean confirm) {
        if (!resetEnabled) {
            return ResponseEntity.status(403)
                    .body("Data reset is disabled. Set app.data.reset-enabled=true only for controlled maintenance.");
        }
        if (!confirm) {
            return ResponseEntity.badRequest().body("Explicit reset confirmation is required");
        }

        try {
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");

            reviewRepository.deleteAllInBatch();
            cartRepository.deleteAllInBatch();
            wishlistRepository.deleteAllInBatch();
            orderItemRepository.deleteAllInBatch();

            try {
                jdbcTemplate.update("DELETE FROM orders_items");
            } catch (Exception ignored) {}

            orderRepository.deleteAllInBatch();
            productRepository.deleteAllInBatch();
            shopRepository.deleteAllInBatch();

            userRepository.findAll().stream()
                    .filter(u -> !"MASTER".equalsIgnoreCase(u.getRole()))
                    .forEach(userRepository::delete);

            entityManager.flush();
            idResetService.resequenceTable("users", "id", List.of(
                    new IdResetService.ForeignKeyRef("shop", "owner_id"),
                    new IdResetService.ForeignKeyRef("cart", "user_id"),
                    new IdResetService.ForeignKeyRef("orders", "users_id")
            ));
            entityManager.clear();

            idResetService.resetAutoIncrement("review");
            idResetService.resetAutoIncrement("cart");
            idResetService.resetAutoIncrement("wishlist");
            idResetService.resetAutoIncrement("order_items");
            try {
                idResetService.resetAutoIncrement("orders_items");
            } catch (Exception ignored) {}
            idResetService.resetAutoIncrement("orders");
            idResetService.resetAutoIncrement("products");
            idResetService.resetAutoIncrement("shop");
            idResetService.resetAutoIncrement("users");

            return ResponseEntity.ok("All products and shops have been reset. Master admin preserved.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error resetting data: " + e.getMessage());
        } finally {
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('MASTER')")
    public ResponseEntity<?> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        long totalUsers = userRepository.count();
        List<User> allUsers = userRepository.findAll();

        stats.put("total_users", totalUsers);
        stats.put("admins", allUsers.stream().filter(u -> "ADMIN".equalsIgnoreCase(u.getRole())).count());
        stats.put("developers", allUsers.stream().filter(u -> "DEVELOPER".equalsIgnoreCase(u.getRole())).count());
        stats.put("regular_users", allUsers.stream().filter(u -> "USER".equalsIgnoreCase(u.getRole())).count());

        List<Shop> shops = shopRepository.findAll();
        stats.put("total_shops", shops.size());
        stats.put("active_shops", shops.stream().filter(s -> "ACTIVE".equals(s.getStatus())).count());
        stats.put("suspended_shops", shops.stream().filter(s -> "SUSPENDED".equals(s.getStatus())).count());

        stats.put("total_products", productRepository.count());

        return ResponseEntity.ok(stats);
    }
}

