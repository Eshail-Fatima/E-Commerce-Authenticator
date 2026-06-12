package com.example.ecommerceauth.controller;

import com.example.ecommerceauth.dto.ShopResponse;
import com.example.ecommerceauth.entity.Shop;
import com.example.ecommerceauth.repository.ShopRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shops")
public class ShopController {

    private final ShopRepository shopRepository;

    public ShopController(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    @GetMapping
    public List<ShopResponse> listShops() {
        return shopRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getShop(@PathVariable Long id) {
        return shopRepository.findById(id)
                .<ResponseEntity<?>>map(shop -> ResponseEntity.ok(toResponse(shop)))
                .orElseGet(() -> ResponseEntity.badRequest().body("Shop not found"));
    }

    private ShopResponse toResponse(Shop shop) {
        return new ShopResponse(
                shop.getId(),
                shop.getName(),
                shop.getCategory(),
                shop.getOwner() != null ? shop.getOwner().getEmail() : null
        );
    }
}
