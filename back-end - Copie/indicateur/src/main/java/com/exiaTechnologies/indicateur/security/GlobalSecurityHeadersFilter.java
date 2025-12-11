package com.exiaTechnologies.indicateur.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class GlobalSecurityHeadersFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("X-XSS-Protection", "1; mode=block");

        // CSP par défaut si absente
        if (!response.containsHeader("Content-Security-Policy")) {
            response.setHeader("Content-Security-Policy",
                    "default-src 'none'; script-src 'self'; style-src 'self'; img-src 'self' data: https:; " +
                            "font-src 'self'; connect-src 'self'; frame-ancestors 'none'; object-src 'none'; " +
                            "form-action 'self'; base-uri 'self'; upgrade-insecure-requests");
        }

        filterChain.doFilter(request, response);
    }
}
