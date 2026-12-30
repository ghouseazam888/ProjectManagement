
package com.projectmanagement.authService.security;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class CookieService {

    public void addTokenCookie(
            HttpServletResponse response,
            String name,
            String token,
            long maxAge) {

        ResponseCookie cookie = ResponseCookie.from(name, token)
                .httpOnly(true)
                .secure(false) // true when using HTTPS in production
                .path("/")
                .maxAge(maxAge / 1000)
                .sameSite("Lax")
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    public void clearTokenCookie(
            HttpServletResponse response,
            String name) {

        ResponseCookie cookie = ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }
}
