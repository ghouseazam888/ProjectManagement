package com.projectmanagement.projectService.security;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Current user = the X-User-Id header set by the API gateway. */
@Component
public class AuthenticationUtil {

    public Long getCurrentUserId() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String id = attrs == null ? null : attrs.getRequest().getHeader("X-User-Id");
        if (id == null) {
            throw new IllegalStateException("X-User-Id header missing (call must come through the gateway)");
        }
        return Long.valueOf(id);
    }
}
