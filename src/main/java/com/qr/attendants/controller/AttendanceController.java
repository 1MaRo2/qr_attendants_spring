package com.qr.attendants.controller;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.security.AuthGuard;
import com.qr.attendants.service.AttendanceService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class AttendanceController {
    private final AttendanceService attendanceService;
    private final AuthGuard authGuard;

    public AttendanceController(AttendanceService attendanceService, AuthGuard authGuard) {
        this.attendanceService = attendanceService;
        this.authGuard = authGuard;
    }

    @PostMapping("/checkIn")
    public ResponseEntity<?> checkIn(@RequestBody(required = false) Map<String, Object> body) {
        Claims claims = authGuard.requireRole(1, 2, 3, 4);
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        Integer sId = toInt(body.get("sID"));
        int role = extractRole(claims);
        Integer tokenUserId = toInt(claims.getSubject());
        if (role == 4) {
            if (sId == null) sId = tokenUserId;
            else if (!sId.equals(tokenUserId)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Students can only check in their own attendance");
            }
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.checkIn(
                sId, str(body.get("QR")), str(body.get("MId"))
        ));
    }

    @GetMapping("/getAttendance")
    public ResponseEntity<?> getAttendance(@RequestParam(required = false, name = "sID") Integer sIdParam,
                                           @RequestParam(required = false, name = "topicId") String topicIdParam,
                                           @RequestParam(required = false, name = "MId") String materialRefParam,
                                           @RequestBody(required = false) Map<String, Object> body) {
        Claims claims = authGuard.requireRole(1, 2, 3, 4);
        Integer sId = sIdParam != null ? sIdParam : (body == null ? null : toInt(body.get("sID")));
        String topicId = topicIdParam != null ? topicIdParam : (body == null ? null : str(body.get("topicId")));
        String materialRef = materialRefParam != null ? materialRefParam : (body == null ? null : str(body.get("MId")));
        int role = extractRole(claims);
        Integer tokenUserId = toInt(claims.getSubject());
        if (role == 4) {
            if (sId != null && !sId.equals(tokenUserId)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Students can only view their own attendance");
            }
            sId = tokenUserId;
        }
        return ResponseEntity.ok(attendanceService.getAttendance(sId, topicId, materialRef));
    }

    @DeleteMapping("/removeAttendance")
    public ResponseEntity<?> removeAttendance(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2);
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        Long id = toLong(body.get("ID"));
        return ResponseEntity.ok(attendanceService.removeAttendance(id));
    }

    private Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private String str(Object v) { return v == null ? null : String.valueOf(v); }

    private int extractRole(Claims claims) {
        Object r = claims.get("role");
        if (r instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(r)); } catch (Exception e) { return -1; }
    }
}
