package com.projectmanagement.gateway.security;

/** Identity headers the gateway sends to downstream services. */
public final class GatewayHeaders {
    public static final String USER_ID = "X-User-Id";
    public static final String USER_ROLE = "X-User-Role";
    private GatewayHeaders() {}
}
