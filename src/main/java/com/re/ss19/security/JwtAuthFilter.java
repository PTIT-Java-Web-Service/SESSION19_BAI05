package com.re.ss19.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final TokenBlacklist tokenBlacklist;

    public JwtAuthFilter(JwtUtil jwtUtil, TokenBlacklist tokenBlacklist) {
        this.jwtUtil = jwtUtil;
        this.tokenBlacklist = tokenBlacklist;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        if (tokenBlacklist.isBlacklisted(token)) {
            sendError(response, HttpServletResponse.SC_FORBIDDEN, "Token has been revoked");
            return;
        }

        JwtUtil.TokenValidationResult result = jwtUtil.validateAccessToken(token);

        switch (result) {
            case EXPIRED:
                sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Access token has expired. Please refresh your token.");
                return;
            case INVALID_SIGNATURE:
                sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid token signature");
                return;
            case MALFORMED:
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Malformed token");
                return;
            case INVALID:
                sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                return;
            case VALID:
                String username = jwtUtil.extractUsername(token);
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
                SecurityContextHolder.getContext().setAuthentication(authToken);
                break;
        }

        filterChain.doFilter(request, response);
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}
