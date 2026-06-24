package com.semiconductor.backend.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.semiconductor.backend.config.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;

    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        try {

            String authHeader =
                    request.getHeader("Authorization");

            log.debug("Authorization Header: {}", authHeader);

            if (authHeader == null
                    || !authHeader.startsWith(
                            "Bearer ")) {

                filterChain.doFilter(
                        request,
                        response);

                return;
            }

            String jwt =
                    authHeader.substring(7);

            log.debug("JWT Token Received");

            String email =
                    jwtService.extractUsername(jwt);

            log.debug("JWT Email: {}", email);

            if (email != null
                    && SecurityContextHolder
                            .getContext()
                            .getAuthentication() == null) {

                UserDetails userDetails =
                        userDetailsService
                                .loadUserByUsername(
                                        email);

                log.debug("User Found: {}", userDetails.getUsername());

                boolean isValid =
                        jwtService.isTokenValid(
                                jwt,
                                userDetails.getUsername());

                log.debug("Token Valid: {}", isValid);

                if (isValid) {

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities());

                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(
                                    authToken);

                    log.debug("Authentication Set Successfully");
                } else {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"success\":false,\"message\":\"Unauthorized: Invalid token\"}");
                    return;
                }
            }

        } catch (Exception e) {
            log.error("JWT Authentication Filter error: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"Unauthorized: " + e.getMessage() + "\"}");
            return;
        }

        filterChain.doFilter(
                request,
                response);
    }
}