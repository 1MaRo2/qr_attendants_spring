package com.qr.attendants.security;

import com.qr.attendants.exception.ApiException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AuthGuard {
    private final JwtUtil jwtUtil;

    public AuthGuard(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    public Claims requireAuth() {
        HttpServletRequest request = currentRequest();
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }
        String token = header.substring(7).trim();
        if (!jwtUtil.isValid(token)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
        return jwtUtil.parse(token);
    }

    public Claims requireRole(int... allowedRoles) {
        Claims claims = requireAuth();
        Integer role = claims.get("role", Integer.class);
        if (role == null) {
            // role may be stored as Number
            Object r = claims.get("role");
            if (r instanceof Number n) role = n.intValue();
        }
        for (int allowed : allowedRoles) {
            if (role != null && role == allowed) return claims;
        }
        throw new ApiException(HttpStatus.FORBIDDEN, "You are not authorized to perform this action");
    }

    public Integer currentUserId() {
        Claims claims = requireAuth();
        try {
            return Integer.parseInt(claims.getSubject());
        } catch (Exception e) {
            return null;
        }
    }

    private HttpServletRequest currentRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "No request context");
        }
        return attrs.getRequest();
    }
}
