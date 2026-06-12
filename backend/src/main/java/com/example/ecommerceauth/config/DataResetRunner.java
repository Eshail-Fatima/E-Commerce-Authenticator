package com.example.ecommerceauth.config;

import com.example.ecommerceauth.repository.CartRepository;
import com.example.ecommerceauth.repository.OrderItemRepository;
import com.example.ecommerceauth.repository.OrderRepository;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.ReviewRepository;
import com.example.ecommerceauth.repository.ShopRepository;
import com.example.ecommerceauth.repository.UserRepository;
import com.example.ecommerceauth.repository.WishlistRepository;
import com.example.ecommerceauth.service.IdResetService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(-5)
public class DataResetRunner implements CommandLineRunner {

    private final boolean resetOnStartup;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final CartRepository cartRepository;
    private final WishlistRepository wishlistRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ReviewRepository reviewRepository;
    private final IdResetService idResetService;
    private final JdbcTemplate jdbcTemplate;

    public DataResetRunner(
            @Value("${app.data.reset-on-startup:false}") boolean resetOnStartup,
            UserRepository userRepository,
            ProductRepository productRepository,
            ShopRepository shopRepository,
            CartRepository cartRepository,
            WishlistRepository wishlistRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ReviewRepository reviewRepository,
            IdResetService idResetService,
            JdbcTemplate jdbcTemplate
    ) {
        this.resetOnStartup = resetOnStartup;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.shopRepository = shopRepository;
        this.cartRepository = cartRepository;
        this.wishlistRepository = wishlistRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.reviewRepository = reviewRepository;
        this.idResetService = idResetService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!resetOnStartup) {
            return;
        }

        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");

        try {
            reviewRepository.deleteAllInBatch();
            cartRepository.deleteAllInBatch();
            wishlistRepository.deleteAllInBatch();
            orderItemRepository.deleteAllInBatch();
            deleteLegacyTableIfExists("orders_items");
            orderRepository.deleteAllInBatch();
            productRepository.deleteAllInBatch();
            shopRepository.deleteAllInBatch();

            userRepository.findAll().stream()
                    .filter(user -> !"MASTER".equalsIgnoreCase(user.getRole()))
                    .forEach(userRepository::delete);

            idResetService.resetAutoIncrement("review");
            idResetService.resetAutoIncrement("cart");
            idResetService.resetAutoIncrement("wishlist");
            idResetService.resetAutoIncrement("order_items");
            resetLegacyAutoIncrement("orders_items");
            idResetService.resetAutoIncrement("orders");
            idResetService.resetAutoIncrement("products");
            idResetService.resetAutoIncrement("shop");
            idResetService.resetAutoIncrement("users");
        } finally {
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private void deleteLegacyTableIfExists(String tableName) {
        try {
            jdbcTemplate.update("DELETE FROM " + tableName);
        } catch (Exception ignored) {
            // Legacy table may not exist on fresh databases
        }
    }

    private void resetLegacyAutoIncrement(String tableName) {
        try {
            idResetService.resetAutoIncrement(tableName);
        } catch (Exception ignored) {
            // Legacy table may not exist on fresh databases
        }
    }
}
