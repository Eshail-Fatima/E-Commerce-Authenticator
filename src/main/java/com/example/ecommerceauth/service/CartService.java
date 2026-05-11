package com.example.ecommerceauth.service;

import com.example.ecommerceauth.entity.CartItem;
import com.example.ecommerceauth.repository.CartItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartItemRepository cartRepository;

    public CartService(CartItemRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    // ADD TO CART
    public CartItem addToCart(CartItem cart) {
        return cartRepository.save(cart);
    }

    // GET USER CART
    public List<CartItem> getUserCart(String email) {
        return cartRepository.findByUserEmail(email);
    }

    // REMOVE ITEM
    public void removeItem(Long id) {
        cartRepository.deleteById(id);
    }
}