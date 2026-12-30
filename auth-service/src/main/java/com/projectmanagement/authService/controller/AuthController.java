
package com.projectmanagement.authService.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;

import com.projectmanagement.authService.dto.*;
import com.projectmanagement.authService.service.AuthService;
import com.projectmanagement.authService.security.CookieService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CookieService cookieService;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse response = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse servletResponse) {

        AuthResponse response = authService.login(request);

        // Store access token in cookie
        cookieService.addTokenCookie(
                servletResponse,
                "accessToken",
                response.getAccessToken(),
                accessTokenExpiration
        );

        // Store refresh token in cookie
        cookieService.addTokenCookie(
                servletResponse,
                "refreshToken",
                response.getRefreshToken(),
                refreshTokenExpiration
        );

        // Do not expose tokens in JSON response
        response.setAccessToken(null);
        response.setRefreshToken(null);

        return ResponseEntity.ok(response);
    }

    // REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(value = "refreshToken", required = false)
            String refreshToken,
            HttpServletResponse servletResponse) {

        if (refreshToken == null || refreshToken.isBlank()) {

            cookieService.clearTokenCookie(servletResponse, "accessToken");
            cookieService.clearTokenCookie(servletResponse, "refreshToken");

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        AuthResponse response = authService.refreshAccessToken(refreshToken);

        // Replace old access token
        cookieService.addTokenCookie(
                servletResponse,
                "accessToken",
                response.getAccessToken(),
                accessTokenExpiration
        );

        // Replace old refresh token with newly generated refresh token
        cookieService.addTokenCookie(
                servletResponse,
                "refreshToken",
                response.getRefreshToken(),
                refreshTokenExpiration
        );

        // Hide tokens from response body
        response.setAccessToken(null);
        response.setRefreshToken(null);

        return ResponseEntity.ok(response);
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            Authentication authentication,
            HttpServletResponse servletResponse) {

        if (authentication == null || !authentication.isAuthenticated()) {

            cookieService.clearTokenCookie(servletResponse, "accessToken");
            cookieService.clearTokenCookie(servletResponse, "refreshToken");

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User is not authenticated");
        }

        // Invalidate tokens by incrementing tokenVersion
        authService.logout(authentication.getName());

        // Clear cookies from browser
        cookieService.clearTokenCookie(servletResponse, "accessToken");
        cookieService.clearTokenCookie(servletResponse, "refreshToken");

        return ResponseEntity.ok("Logged out successfully");
    }
}
