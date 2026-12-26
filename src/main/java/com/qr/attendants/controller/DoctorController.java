package com.qr.attendants.controller;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.security.AuthGuard;
import com.qr.attendants.service.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class DoctorController {
    private final DoctorService doctorService;
    private final AuthGuard authGuard;

    public DoctorController(DoctorService doctorService, AuthGuard authGuard) {
        this.doctorService = doctorService;
        this.authGuard = authGuard;
    }

    @PostMapping("/addtopic")
    public ResponseEntity<?> addTopic(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2, 3); // admin/super admin/doctor
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.addTopic(str(body.get("Name")), toInt(body.get("Mat_ID"))));
    }

    // GET with body preserved for original API behavior; query param also supported
    @GetMapping("/getDrmat")
    public ResponseEntity<?> getDrMat(@RequestBody(required = false) Map<String, Object> body,
                                      @RequestParam(required = false, name = "dID") Integer dIdParam) {
        authGuard.requireRole(1, 2, 3);
        Integer dId = dIdParam != null ? dIdParam : (body == null ? null : toInt(body.get("dID")));
        return ResponseEntity.ok(doctorService.getDoctorMaterials(dId));
    }

    @GetMapping("/getDrAlltopic")
    public ResponseEntity<?> getDrAllTopic(@RequestBody(required = false) Map<String, Object> body,
                                           @RequestParam(required = false, name = "MId") String mIdParam) {
        authGuard.requireRole(1, 2, 3);
        String mId = mIdParam != null ? mIdParam : (body == null ? null : str(body.get("MId")));
        return ResponseEntity.ok(doctorService.getAllTopics(mId));
    }

    @GetMapping("/getDronetopic")
    public ResponseEntity<?> getDrOneTopic(@RequestBody(required = false) Map<String, Object> body,
                                           @RequestParam(required = false, name = "MId") String mIdParam) {
        authGuard.requireRole(1, 2, 3);
        String mId = mIdParam != null ? mIdParam : (body == null ? null : str(body.get("MId")));
        return ResponseEntity.ok(doctorService.getOneTopic(mId));
    }

    @DeleteMapping("/removetopic")
    public ResponseEntity<?> removeTopic(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2, 3);
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        String name = str(body.get("Name"));
        String matRef = str(body.get("Mat_ref"));
        return ResponseEntity.ok(doctorService.removeTopic(name, matRef));
    }

    @PutMapping("/updateDronetopic")
    public ResponseEntity<?> updateTopic(@RequestBody(required = false) Map<String, Object> body) {
        authGuard.requireRole(1, 2, 3);
        if (body == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Request body is required");
        String mId = str(body.get("MId"));
        String name = str(body.get("Name"));
        return ResponseEntity.ok(doctorService.updateTopic(mId, name));
    }

    private Integer toInt(Object v) { if (v == null) return null; if (v instanceof Number n) return n.intValue(); try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; } }
    private String str(Object v) { return v == null ? null : String.valueOf(v); }
}
