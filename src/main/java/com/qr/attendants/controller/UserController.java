package com.qr.attendants.controller;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.security.AuthGuard;
import com.qr.attendants.service.UserService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class UserController {
    private final UserService userService;
    private final AuthGuard authGuard;

    public UserController(UserService userService, AuthGuard authGuard) {
        this.userService = userService;
        this.authGuard = authGuard;
    }

    @PostMapping("/logIn")
    public ResponseEntity<?> login(@RequestBody(required = false) Map<String, Object> body) {
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        String email = body.get("Email") != null ? String.valueOf(body.get("Email")) : null;
        String password = body.get("Password") != null ? String.valueOf(body.get("Password")) : null;
        return ResponseEntity.ok(userService.login(email, password));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestBody(required = false) Map<String, Object> body) {
        Claims claims = authGuard.requireAuth();
        Integer id = body == null ? null : toInt(body.get("ID"));
        if (id == null) id = toInt(claims.getSubject());
        // only self or super admin
        Integer tokenUserId = toInt(claims.getSubject());
        int role = extractRole(claims);
        if (role != 1 && tokenUserId != null && !tokenUserId.equals(id)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only logout your own account");
        }
        return ResponseEntity.ok(userService.logout(id));
    }

    @PutMapping("/changePassword")
    public ResponseEntity<?> changePassword(@RequestBody(required = false) Map<String, Object> body) {
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        Claims claims = authGuard.requireAuth();
        Integer id = toInt(body.get("ID"));
        Integer tokenUserId = toInt(claims.getSubject());
        if (id == null) id = tokenUserId;
        int role = extractRole(claims);
        if (role != 1 && tokenUserId != null && !tokenUserId.equals(id)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only change your own password");
        }
        String oldPassword = body.get("oldPassword") != null ? String.valueOf(body.get("oldPassword")) : null;
        String newPassword = body.get("newPassword") != null ? String.valueOf(body.get("newPassword")) : null;
        String cPassword = body.get("cPassword") != null ? String.valueOf(body.get("cPassword")) : null;
        return ResponseEntity.ok(userService.changePassword(id, oldPassword, newPassword, cPassword));
    }

    @GetMapping("/app")
    public ResponseEntity<?> home() {
        return ResponseEntity.ok(Map.of("status", "hello"));
    }

    private Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private int extractRole(Claims claims) {
        Object r = claims.get("role");
        if (r instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(r)); } catch (Exception e) { return -1; }
    }
}
