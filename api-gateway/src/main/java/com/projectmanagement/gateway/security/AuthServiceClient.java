package com.projectmanagement.gateway.security;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * The ONLY place in the system that validates an access token.
 * auth-service checks signature, expiry and tokenVersion (logout-all-devices).
 */
@Component
public class AuthServiceClient {

    public record AuthenticatedUser(Long userId, String role) {
    }

    private final RestClient restClient;

    public AuthServiceClient(@Value("${auth.service-url}") String authServiceUrl) {
        this.restClient = RestClient.builder().baseUrl(authServiceUrl).build();
    }

    /** @return the user, or null when the token is invalid/expired. Throws if auth-service is down. */
    @SuppressWarnings("unchecked")
    public AuthenticatedUser validate(String accessToken) {
        try {
            Map<String, Object> body = restClient.get()
                    .uri("/api/auth/profile")
                    .header(HttpHeaders.COOKIE, "accessToken=" + accessToken)
                    .retrieve()
                    .body(Map.class);

            if (body == null
                    || !(body.get("userId") instanceof Number id)
                    || !(body.get("role") instanceof String role)) {
                return null;
            }
            return new AuthenticatedUser(id.longValue(), role);

        } catch (RestClientResponseException ex) {
            return null; // 401/403 from auth-service
        }
    }
}
