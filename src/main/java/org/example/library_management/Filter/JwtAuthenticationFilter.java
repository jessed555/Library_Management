package org.example.library_management.Filter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.library_management.Entity.User;
import org.example.library_management.Repository.UserRepository;
import org.example.library_management.Service.JwtService;
import org.slf4j.MDC;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String traceId = UUID.randomUUID().toString().substring(0, 8);
            MDC.put("traceId", traceId);
            response.setHeader("X-Trace-ID", traceId);

            String token = request.getHeader("Authorization");

            // Even if this returns early, the outer finally block will still call MDC.clear()
            if (token == null || !token.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            token = token.substring(7);

            // 2. Inner try/catch isolates JWT errors without aborting the filter chain prematurely
            try {
                String email = jwtService.extractUsername(token);
                User user = userRepository.findByEmail(email);

                if (user != null && jwtService.isTokenValid(token, user)) {
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(
                                    user,
                                    null,
                                    Collections.singletonList(
                                            new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
                                    )
                            );

                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);

                    // Optional: Add the authenticated user's email to MDC for downstream logs
                    MDC.put("userEmail", user.getEmail());
                }

            } catch (JwtException | IllegalArgumentException e) {
                log.warn("Invalid JWT token on request to {}: {}", request.getRequestURI(), e.getMessage());
                SecurityContextHolder.clearContext();
            }

            // 3. Controllers & Services execute here while traceId and userEmail are active in MDC
            filterChain.doFilter(request, response);

        } finally {
            // 4. Runs after the controller finishes (or if an exception occurs)
            MDC.clear();
        }
    }
}
