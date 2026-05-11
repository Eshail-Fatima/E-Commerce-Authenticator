package com.example.ecommerceauth.service;

import com.example.ecommerceauth.entity.Product;
import com.example.ecommerceauth.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ADD PRODUCT
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // GET ALL PRODUCTS
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // UPDATE PRODUCT
    public Product updateProduct(Long id, Product updatedProduct) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found"));

        product.setName(updatedProduct.getName());
        product.setPrice(updatedProduct.getPrice());

        return productRepository.save(product);
    }

    // DELETE PRODUCT
    public String deleteProduct(Long id) {

        productRepository.deleteById(id);

        return "Product Deleted Successfully";
    }
}