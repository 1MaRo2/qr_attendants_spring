package com.qr.attendants.controller;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.repository.SuperAdminRepository;
import com.qr.attendants.security.AuthGuard;
import com.qr.attendants.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class SuperAdminController {
    private final AdminService adminService;
    private final AuthGuard authGuard;
    private final SuperAdminRepository superAdminRepository;

    public SuperAdminController(AdminService adminService, AuthGuard authGuard, SuperAdminRepository superAdminRepository) {
        this.adminService = adminService;
        this.authGuard = authGuard;
        this.superAdminRepository = superAdminRepository;
    }

    @PostMapping("/addAdmin")
    public ResponseEntity<?> addAdmin(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1); // super admin only
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addAdmin(
                toInt(body.get("ID")),
                str(body.get("Name")),
                str(body.get("Email")),
                str(body.get("Password"))
        ));
    }

    @PostMapping("/add_S_Admin")
    public ResponseEntity<?> addSuperAdmin(@RequestBody(required = false) Map<String, Object> body) {
        // Bootstrap: allow creating the first super admin when none exists. After that, require super-admin auth.
        if (superAdminRepository.count() > 0) {
            authGuard.requireRole(1);
        }
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addSuperAdmin(
                toInt(body.get("ID")),
                str(body.get("Name")),
                str(body.get("Email")),
                str(body.get("Password"))
        ));
    }

    private Integer toInt(Object v) { if (v == null) return null; if (v instanceof Number n) return n.intValue(); try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; } }
    private String str(Object v) { return v == null ? null : String.valueOf(v); }
}
