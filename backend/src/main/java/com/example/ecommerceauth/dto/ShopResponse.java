package com.example.ecommerceauth.dto;

public class ShopResponse {

    private Long id;
    private String name;
    private String category;
    private String ownerEmail;

    public ShopResponse(Long id, String name, String category, String ownerEmail) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.ownerEmail = ownerEmail;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }
}
