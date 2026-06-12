package com.example.ecommerceauth.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // MANY CART ITEMS CAN BELONG TO ONE USER
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // MANY CART ITEMS CAN HAVE ONE PRODUCT
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    private int quantity;

    // ================= GETTERS & SETTERS =================

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}