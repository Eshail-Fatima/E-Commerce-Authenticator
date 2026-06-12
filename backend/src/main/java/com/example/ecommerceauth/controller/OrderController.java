package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.entity.Cart;
import com.example.ecommerceauth.entity.OrderItem;
import com.example.ecommerceauth.entity.OrderStatus;
import com.example.ecommerceauth.entity.Orders;
import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.CartRepository;
import com.example.ecommerceauth.repository.OrderRepository;
import com.example.ecommerceauth.repository.ProductRepository;
import com.example.ecommerceauth.repository.UserRepository;
import com.example.ecommerceauth.service.IdResetService;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final IdResetService idResetService;

    public OrderController(OrderRepository orderRepository,
                           CartRepository cartRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository,
                           IdResetService idResetService) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.idResetService = idResetService;
    }

    @PostMapping("/checkout")
    @Transactional
    public ResponseEntity<?> checkout(Authentication authentication) {

        User user = findAuthenticatedUser(authentication);

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("User not found");
        }

        List<Cart> carts = cartRepository.findByUser(user);

        if (carts.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Cart is empty");
        }

        for (Cart cart : carts) {
            Product product = cart.getProduct();

            if (product.getStock() < cart.getQuantity()) {
                return ResponseEntity.badRequest()
                        .body(product.getName() + " out of stock");
            }
        }

        Orders order = new Orders();
        order.setUsers(user);
        order.setUserEmail(user.getEmail());
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());

        double total = 0;
        int totalQuantity = 0;

        for (Cart cart : carts) {
            Product product = cart.getProduct();

            product.setStock(product.getStock() - cart.getQuantity());
            productRepository.save(product);

            order.getItems().add(
                    new OrderItem(
                            product.getId(),
                            product.getName(),
                            product.getPrice(),
                            cart.getQuantity()
                    )
            );

            total += product.getPrice() * cart.getQuantity();
            totalQuantity += cart.getQuantity();
        }

        order.setProductName(carts.size() == 1
                ? carts.get(0).getProduct().getName()
                : "Multiple items");
        order.setQuantity(totalQuantity);
        order.setTotalPrice(total);

        Orders saved = orderRepository.save(order);
        cartRepository.deleteAll(carts);
        idResetService.resetAutoIncrement("cart");

        Map<String, Object> response = new HashMap<>();
        response.put("id", saved.getId());
        response.put("status", saved.getStatus().name());
        response.put("totalPrice", saved.getTotalPrice());
        response.put("quantity", saved.getQuantity());
        response.put("productName", saved.getProductName());
        response.put("orderDate", saved.getOrderDate());
        response.put("message", "Order placed successfully");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteOrder(
            @PathVariable Long id,
            Authentication authentication
    ) {
        Orders order = orderRepository.findById(id).orElse(null);

        if (order == null) {
            return ResponseEntity.badRequest().body("Order not found");
        }

        User currentUser = findAuthenticatedUser(authentication);
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")
                        || a.getAuthority().equals("ROLE_DEVELOPER")
                        || a.getAuthority().equals("ROLE_MASTER"));

        if (currentUser == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        if (!isAdmin && !order.getUserEmail().equals(currentUser.getEmail())) {
            return ResponseEntity.status(403).body("You can only delete your own orders");
        }

        orderRepository.delete(order);
        idResetService.resetAutoIncrement("orders");
        idResetService.resetAutoIncrement("order_items");

        return ResponseEntity.ok("Order deleted");
    }

    @GetMapping("/my")
    public List<Orders> myOrders(Authentication authentication) {

        String email = authentication.getName();

        return orderRepository.findByUserEmail(email);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status
    ) {

        Orders order = orderRepository
                .findById(id)
                .orElse(null);

        if (order == null) {
            return ResponseEntity.badRequest()
                    .body("Order not found");
        }

        order.setStatus(status);

        orderRepository.save(order);

        return ResponseEntity.ok("Order Status Updated");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @GetMapping("/all")
    public List<Orders> allOrders() {
        return orderRepository.findAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @GetMapping("/total-sales")
    public double totalSales() {

        List<Orders> orders = orderRepository.findAll();

        double total = 0;

        for (Orders order : orders) {
            total += order.getTotalPrice();
        }

        return total;
    }

    @GetMapping("/count")
    public long totalOrders() {
        return orderRepository.count();
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my-orders")
    public ResponseEntity<?> getMyOrders(
            Authentication authentication
    ) {

        User user = findAuthenticatedUser(authentication);

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("User not found");
        }

        List<Orders> orders = orderRepository.findByUser(user);

        return ResponseEntity.ok(orders);
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody Orders order,
                                         Authentication authentication) {

        User user = findAuthenticatedUser(authentication);

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("User not found");
        }

        order.setUsers(user);
        order.setUserEmail(user.getEmail());
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDateTime.now());

        return ResponseEntity.ok(orderRepository.save(order));
    }

    private User findAuthenticatedUser(Authentication authentication) {
        if (authentication == null) {
            return null;
        }

        return userRepository.findByEmail(authentication.getName())
                .orElse(null);
    }
}
