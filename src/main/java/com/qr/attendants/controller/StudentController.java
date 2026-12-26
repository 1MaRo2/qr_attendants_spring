package com.qr.attendants.controller;

import com.qr.attendants.security.AuthGuard;
import com.qr.attendants.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class StudentController {
    private final StudentService studentService;
    private final AuthGuard authGuard;

    public StudentController(StudentService studentService, AuthGuard authGuard) {
        this.studentService = studentService;
        this.authGuard = authGuard;
    }

    @GetMapping("/getStmat")
    public ResponseEntity<?> getStMat(@RequestBody(required = false) Map<String, Object> body,
                                      @RequestParam(required = false, name = "sID") Integer sIdParam) {
        authGuard.requireRole(1, 2, 4); // super admin/admin/student
        Integer sId = sIdParam != null ? sIdParam : (body == null ? null : toInt(body.get("sID")));
        return ResponseEntity.ok(studentService.getStudentMaterials(sId));
    }

    @GetMapping("/getStAlltopic")
    public ResponseEntity<?> getStAllTopic(@RequestBody(required = false) Map<String, Object> body,
                                           @RequestParam(required = false, name = "MId") String mIdParam) {
        authGuard.requireRole(1, 2, 3, 4);
        String mId = mIdParam != null ? mIdParam : (body == null ? null : str(body.get("MId")));
        return ResponseEntity.ok(studentService.getAllTopics(mId));
    }

    @GetMapping("/getStonetopic")
    public ResponseEntity<?> getStOneTopic(@RequestBody(required = false) Map<String, Object> body,
                                           @RequestParam(required = false, name = "MId") String mIdParam) {
        authGuard.requireRole(1, 2, 3, 4);
        String mId = mIdParam != null ? mIdParam : (body == null ? null : str(body.get("MId")));
        return ResponseEntity.ok(studentService.getOneTopic(mId));
    }

    private Integer toInt(Object v) { if (v == null) return null; if (v instanceof Number n) return n.intValue(); try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; } }
    private String str(Object v) { return v == null ? null : String.valueOf(v); }
}
