package com.projectmanagement.gateway.web;

import java.util.Map;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * One CSRF endpoint for the whole system (replaces the copies in auth-service and project-service).
 * The old paths stay as aliases so the frontend keeps working unchanged.
 */
@RestController
public class CsrfController {

    @GetMapping({"/api/csrf", "/api/auth/csrf", "/api/projects/csrf"})
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }
}
