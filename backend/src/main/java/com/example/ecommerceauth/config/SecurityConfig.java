package com.example.ecommerceauth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/auth.html",
                                "/cart.html",
                                "/wishlist.html",
                                "/orders.html",
                                "/admin.html",
                                "/master.html",
                                "/styles.css",
                                "/common.js",
                                "/auth/register",
                                "/auth/login",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // SHOPS & PRODUCTS (public browse)
                        .requestMatchers("/shops", "/shops/**").permitAll()
                        .requestMatchers(
                                "/products",
                                "/products/{id}",
                                "/products/search",
                                "/products/shop/**",
                                "/products/category/{category}",
                                "/products/paged",
                                "/products/count"
                        ).permitAll()

                        // UPLOADS
                        .requestMatchers("/uploads/**").permitAll()

                        // CART
                        .requestMatchers("/cart/**").authenticated()

                        // ORDERS
                        .requestMatchers("/orders/**").authenticated()

                        // REVIEWS
                        .requestMatchers("/reviews/**").authenticated()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // IMPORTANT
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
