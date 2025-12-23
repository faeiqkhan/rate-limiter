package com.faeiq.ratelimiter.filter;

import com.faeiq.ratelimiter.config.RateLimiterProperties;
import com.faeiq.ratelimiter.security.JwtUtil;
import com.faeiq.ratelimiter.service.RateLimiterService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimiterService rateLimiterService;
    private final RateLimiterProperties properties;
    private final JwtUtil jwtUtil;

    public RateLimitFilter(
            RateLimiterService rateLimiterService,
            RateLimiterProperties properties,
            JwtUtil jwtUtil
    ) {
        this.rateLimiterService = rateLimiterService;
        this.properties = properties;
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        if (isExcluded(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.getWriter().write("Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring(7);
        String userId;

        try {
            userId = jwtUtil.extractUserId(token);
        } catch (Exception e) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.getWriter().write("Invalid JWT token");
            return;
        }

        boolean allowed = rateLimiterService.isAllowed(userId);

        if (!allowed) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.getWriter().write("Rate limit exceeded. Try again later.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isExcluded(String requestPath) {
        List<String> excludedPaths = properties.getExcludedPaths();
        return excludedPaths != null &&
                excludedPaths.stream().anyMatch(requestPath::startsWith);
    }
}
