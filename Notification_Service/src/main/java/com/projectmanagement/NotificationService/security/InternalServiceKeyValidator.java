
package com.projectmanagement.NotificationService.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InternalServiceKeyValidator {

    @Value("${internal.service-key}")
    private String expectedKey;

    public boolean isValid(String receivedKey) {

        if (receivedKey == null) {
            return false;
        }

        return MessageDigest.isEqual(
                expectedKey.getBytes(StandardCharsets.UTF_8),
                receivedKey.getBytes(StandardCharsets.UTF_8)
        );
    }
}
