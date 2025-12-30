package com.example.demo.config;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = null;

        // taking the token from the cookie
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if (c.getName().equals("authToken")) {
                    token = c.getValue();
                    break;
                }
            }
        }

        if (token != null) {
            try {
                // get email from the JWT
                String email = jwtService.extractEmail(token);

                // only set auth if it is not already set
                if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    Optional<User> userOpt = userRepository.findByEmail(email);

                    // if user exists in DB
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();

                        // creating an authentication object
                        UsernamePasswordAuthenticationToken auth =
                                new UsernamePasswordAuthenticationToken(
                                        user,
                                        null,
                                        List.of()   // no roles used here
                                );

                        // setting the user as logged-in for this request
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (Exception e) {
                // if token is wrong we simply don't log the user in
            }
        }

        // continue the rest of the request
        filterChain.doFilter(request, response);
    }
}
