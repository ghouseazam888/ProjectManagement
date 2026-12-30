package com.projectmanagement.gateway.security;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

/**
 * Removes any identity headers a client tried to send (spoofing) and, for
 * authenticated requests, injects the real ones that downstream services trust.
 */
class IdentityHeaderRequest extends HttpServletRequestWrapper {

    private static final Set<String> PROTECTED = Set.of(
            GatewayHeaders.USER_ID.toLowerCase(Locale.ROOT),
            GatewayHeaders.USER_ROLE.toLowerCase(Locale.ROOT));

    private final Map<String, String> injected = new HashMap<>();

    IdentityHeaderRequest(HttpServletRequest request) {
        super(request);
    }

    void put(String name, String value) {
        injected.put(name.toLowerCase(Locale.ROOT), value);
    }

    @Override
    public String getHeader(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (PROTECTED.contains(key)) {
            return injected.get(key);
        }
        return super.getHeader(name);
    }

    @Override
    public java.util.Enumeration<String> getHeaders(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (PROTECTED.contains(key)) {
            String v = injected.get(key);
            return v == null ? Collections.emptyEnumeration()
                    : Collections.enumeration(List.of(v));
        }
        return super.getHeaders(name);
    }

    @Override
    public java.util.Enumeration<String> getHeaderNames() {
        Set<String> names = new java.util.LinkedHashSet<>();
        for (String n : Collections.list(super.getHeaderNames())) {
            if (!PROTECTED.contains(n.toLowerCase(Locale.ROOT))) {
                names.add(n);
            }
        }
        injected.keySet().forEach(names::add);
        return Collections.enumeration(names);
    }
}
