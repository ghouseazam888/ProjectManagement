package com.projectmanagement.gateway.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Authenticates once, at the edge. Downstream services receive
 * X-User-Id / X-User-Role and never see the JWT again.
 */
@Component
public class GatewayJwtFilter extends OncePerRequestFilter {

    private final AuthServiceClient authClient;
    public GatewayJwtFilter(AuthServiceClient authClient) {
        this.authClient = authClient;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        IdentityHeaderRequest wrapped = new IdentityHeaderRequest(request); // strips spoofed headers
        String token = extractToken(request);

        if (token != null) {
            try {
                AuthServiceClient.AuthenticatedUser user = authClient.validate(token);

                if (user == null) {
                    reject(response, HttpServletResponse.SC_UNAUTHORIZED,
                            "Invalid or expired access token");
                    return;
                }

                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(
                                user.userId(), null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + user.role()))));

                wrapped.put(GatewayHeaders.USER_ID, String.valueOf(user.userId()));
                wrapped.put(GatewayHeaders.USER_ROLE, user.role());

            } catch (ResourceAccessException ex) {
                reject(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Auth Service is unavailable");
                return;
            }
        }

        chain.doFilter(wrapped, response);
    }

    private String extractToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie c : request.getCookies()) {
            if ("accessToken".equals(c.getName()) && c.getValue() != null && !c.getValue().isBlank()) {
                return c.getValue();
            }
        }
        return null;
    }

    private void reject(HttpServletResponse response, int status, String message) throws IOException {
        SecurityContextHolder.clearContext();
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
