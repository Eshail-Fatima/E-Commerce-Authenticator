package com.example.ecommerceauth.service;

import com.example.ecommerceauth.entity.Orders;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.CartRepository;
import com.example.ecommerceauth.repository.OrderRepository;
import com.example.ecommerceauth.repository.ReviewRepository;
import com.example.ecommerceauth.repository.ShopRepository;
import com.example.ecommerceauth.repository.UserRepository;
import com.example.ecommerceauth.repository.WishlistRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserDeletionService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final WishlistRepository wishlistRepository;
    private final OrderRepository orderRepository;
    private final ReviewRepository reviewRepository;
    private final ShopRepository shopRepository;
    private final IdResetService idResetService;

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

    public UserDeletionService(UserRepository userRepository,
                               CartRepository cartRepository,
                               WishlistRepository wishlistRepository,
                               OrderRepository orderRepository,
                               ReviewRepository reviewRepository,
                               ShopRepository shopRepository,
                               IdResetService idResetService) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.wishlistRepository = wishlistRepository;
        this.orderRepository = orderRepository;
        this.reviewRepository = reviewRepository;
        this.shopRepository = shopRepository;
        this.idResetService = idResetService;
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if ("MASTER".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Cannot delete the master account");
        }

        String email = user.getEmail();

        cartRepository.deleteAll(cartRepository.findByUser(user));
        wishlistRepository.deleteAll(wishlistRepository.findByUserEmail(email));

        List<Orders> orders = new ArrayList<>(orderRepository.findByUser(user));
        orderRepository.findByUserEmail(email).forEach(order -> {
            if (orders.stream().noneMatch(existing -> existing.getId().equals(order.getId()))) {
                orders.add(order);
            }
        });
        orderRepository.deleteAll(orders);

        reviewRepository.deleteAll(reviewRepository.findByUserEmail(email));

        shopRepository.findByOwner(user).ifPresent(shopRepository::delete);

        userRepository.delete(user);

        entityManager.flush();

        idResetService.resequenceTable("users", "id", java.util.List.of(
                new IdResetService.ForeignKeyRef("shop", "owner_id"),
                new IdResetService.ForeignKeyRef("cart", "user_id"),
                new IdResetService.ForeignKeyRef("orders", "users_id")
        ));

        entityManager.clear();

        resetUserRelatedSequences();
    }

    public void resetUserRelatedSequences() {
        idResetService.resetAutoIncrement("cart");
        idResetService.resetAutoIncrement("wishlist");
        idResetService.resetAutoIncrement("orders");
        idResetService.resetAutoIncrement("order_items");
        idResetService.resetAutoIncrement("products");
        idResetService.resetAutoIncrement("shop");
        idResetService.resetAutoIncrement("users");
    }
}
