package com.example.ecommerceauth.service;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.entity.Shop;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.ShopRepository;
import com.example.ecommerceauth.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class ProductShopService {

    private final UserRepository userRepository;
    private final ShopRepository shopRepository;

    public ProductShopService(UserRepository userRepository, ShopRepository shopRepository) {
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
    }

    public Shop requireAdminShop(Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        return shopRepository.findByOwner(user)
                .orElseThrow(() -> new RuntimeException("No shop linked to this admin account"));
    }

    public void verifyProductOwnership(Product product, Shop shop) {
        if (product.getShop() == null || !product.getShop().getId().equals(shop.getId())) {
            throw new RuntimeException("You can only manage products in your own shop");
        }
    }
}
