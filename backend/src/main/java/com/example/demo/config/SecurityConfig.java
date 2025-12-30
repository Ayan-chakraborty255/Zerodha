package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {}) // ✅ Uses your CorsConfig rules

            .authorizeHttpRequests(auth -> auth
                // ✅ Public routes
                .requestMatchers(
                        "/api/user/signup",
                        "/api/user/login",
                        "/api/user/verify",
                        "/api/user/me"
                ).permitAll()

                // ✅ Everything else requires authentication
                .anyRequest().authenticated()
            )

            // ✅ JWT Filter to validate cookie tokens
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
