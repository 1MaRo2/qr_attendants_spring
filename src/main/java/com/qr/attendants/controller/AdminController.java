package com.qr.attendants.controller;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.security.AuthGuard;
import com.qr.attendants.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class AdminController {
    private final AdminService adminService;
    private final AuthGuard authGuard;

    public AdminController(AdminService adminService, AuthGuard authGuard) {
        this.adminService = adminService;
        this.authGuard = authGuard;
    }

    @PostMapping("/addStudent")
    public ResponseEntity<?> addStudent(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2); // super admin or admin
        requireBody(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addStudent(
                toInt(body.get("ID")), str(body.get("Name")), str(body.get("Email")),
                toInt(body.get("Level")), toStringList(body.get("Subjects")), str(body.get("Password"))
        ));
    }

    @PostMapping("/addDoctor")
    public ResponseEntity<?> addDoctor(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2);
        requireBody(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addDoctor(
                toInt(body.get("ID")), str(body.get("Name")), str(body.get("Email")),
                toIntList(body.get("matrials")), toStringList(body.get("Subjects")), str(body.get("Password"))
        ));
    }

    @PostMapping("/addMatrial")
    public ResponseEntity<?> addMatrial(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2);
        requireBody(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.addMatrial(
                toInt(body.get("ID")), str(body.get("Name")), str(body.get("Code")), toInt(body.get("Level"))
        ));
    }

    @PostMapping("/addMatrialtoDoc")
    public ResponseEntity<?> addMatrialToDoc(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2);
        requireBody(body);
        return ResponseEntity.ok(adminService.addMatrialToDoctor(toInt(body.get("mID")), toInt(body.get("dID"))));
    }

    @PostMapping("/addMatrialtoOneStud")
    public ResponseEntity<?> addMatrialToOneStud(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2);
        requireBody(body);
        return ResponseEntity.ok(adminService.addMatrialToOneStudent(toInt(body.get("mID")), toInt(body.get("sID"))));
    }

    @PutMapping("/AddMatrialToAllStud")
    public ResponseEntity<?> addMatrialToAllStud(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2);
        requireBody(body);
        return ResponseEntity.ok(adminService.addMatrialToAllStudents(toInt(body.get("mID")), toInt(body.get("sLv"))));
    }

    @PatchMapping("/RemoveMatrialtoOneStud")
    public ResponseEntity<?> removeMatrialToOneStud(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2);
        requireBody(body);
        return ResponseEntity.ok(adminService.removeMatrialFromOneStudent(toInt(body.get("mID")), toInt(body.get("sID"))));
    }

    private void requireBody(Map<String, Object> body) { if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required"); }
    private Integer toInt(Object v) { if (v == null) return null; if (v instanceof Number n) return n.intValue(); try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; } }
    private String str(Object v) { return v == null ? null : String.valueOf(v); }
    @SuppressWarnings("unchecked")
    private List<String> toStringList(Object v) {
        if (v == null) return null;
        if (v instanceof List<?> list) return list.stream().map(String::valueOf).toList();
        return null;
    }
    @SuppressWarnings("unchecked")
    private List<Integer> toIntList(Object v) {
        if (v == null) return null;
        if (v instanceof List<?> list) {
            List<Integer> out = new ArrayList<>();
            for (Object x : list) {
                if (x instanceof Number n) out.add(n.intValue());
                else { try { out.add(Integer.parseInt(String.valueOf(x))); } catch (Exception ignored) {} }
            }
            return out;
        }
        return null;
    }
}

