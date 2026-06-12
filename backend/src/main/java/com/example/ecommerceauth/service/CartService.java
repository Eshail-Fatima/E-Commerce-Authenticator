package com.example.ecommerceauth.service;

import com.example.ecommerceauth.entity.Cart;
import com.example.ecommerceauth.entity.User;
import com.example.ecommerceauth.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;

    public CartService(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    // ADD TO CART
    public Cart addToCart(Cart cart) {
        return cartRepository.save(cart);
    }

    // GET USER CART
    public List<Cart> getUserCart(User user) {
        return cartRepository.findByUser(user);
    }
    // REMOVE ITEM
    public void removeItem(Long id) {
        cartRepository.deleteById(id);
    }
}