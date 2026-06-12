package com.example.ecommerceauth.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(-10)
public class OrderStatusMigration implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public OrderStatusMigration(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.update(
                    "UPDATE orders SET status = 'SHIPPED' WHERE status = 'SHIPPING'"
            );
        } catch (Exception ignored) {
            // Table may not exist yet on first run
        }
    }
}
