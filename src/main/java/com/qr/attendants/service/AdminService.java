package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.*;
import com.qr.attendants.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class AdminService {
    private final UserRepository userRepository;
    private final MaterialRepository materialRepository;
    private final StudentMaterialRepository studentMaterialRepository;
    private final DoctorMaterialRepository doctorMaterialRepository;
    private final EntityResolver resolver;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, MaterialRepository materialRepository,
                        StudentMaterialRepository studentMaterialRepository,
                        DoctorMaterialRepository doctorMaterialRepository,
                        EntityResolver resolver, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.materialRepository = materialRepository;
        this.studentMaterialRepository = studentMaterialRepository;
        this.doctorMaterialRepository = doctorMaterialRepository;
        this.resolver = resolver;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, Object> addAdmin(Integer id, String name, String email, String rawPassword) {
        return createUser(id, name, email, rawPassword, 2, null);
    }

    public Map<String, Object> addSuperAdmin(Integer id, String name, String email, String rawPassword) {
        return createUser(id, name, email, rawPassword, 1, null);
    }

    public Map<String, Object> addStudent(Integer id, String name, String email, Integer level,
                                          List<String> subjects, String rawPassword) {
        Map<String, Object> result = createUser(id, name, email, rawPassword, 4, level);
        User student = resolver.requireUser(id, "Student not found");
        if (subjects != null) {
            Set<Integer> codes = new LinkedHashSet<>();
            for (Object entry : subjects) {
                Integer code = resolver.asInt(String.valueOf(entry));
                if (code == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid Subject ID");
                codes.add(code);
            }
            for (Integer code : codes) {
                Material m = materialRepository.findByMaterialCode(code)
                        .orElseThrow(() -> notFound("Material not found: " + code));
                if (!studentMaterialRepository.existsByStudentIdAndMaterialId(student.getId(), m.getId())) {
                    studentMaterialRepository.save(new StudentMaterial(student, m));
                }
            }
        }
        return result;
    }

    public Map<String, Object> addDoctor(Integer id, String name, String email,
                                         List<Integer> matrials, List<String> subjects, String rawPassword) {
        Map<String, Object> result = createUser(id, name, email, rawPassword, 3, null);
        User doctor = resolver.requireUser(id, "Doctor not found");
        Set<Integer> codes = new LinkedHashSet<>();
        if (matrials != null) codes.addAll(matrials);
        if (subjects != null) {
            for (Object entry : subjects) {
                Integer code = resolver.asInt(String.valueOf(entry));
                if (code == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid Subject ID");
                codes.add(code);
            }
        }
        for (Integer code : codes) {
            Material m = materialRepository.findByMaterialCode(code)
                    .orElseThrow(() -> notFound("Material not found: " + code));
            if (!doctorMaterialRepository.existsByDoctorIdAndMaterialId(doctor.getId(), m.getId())) {
                doctorMaterialRepository.save(new DoctorMaterial(doctor, m));
            }
        }
        return result;
    }

    private Map<String, Object> createUser(Integer id, String name, String email, String rawPassword,
                                           int role, Integer level) {
        require(id != null, "ID is required");
        require(!isBlank(name), "Name is required");
        require(!isBlank(email), "Email is required");
        require(!isBlank(rawPassword), "Password is required");
        if (userRepository.existsByUserCode(id)) throw conflict("ID already exists");
        if (userRepository.existsByEmail(email.trim())) throw conflict("Email already exists");

        User u = new User();
        u.setUserCode(id);
        u.setName(name.trim());
        u.setEmail(email.trim());
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setLevel(level);
        u.setLoggedIn(false);
        userRepository.save(u);

        String label = switch (role) {
            case 1 -> "Super admin created";
            case 2 -> "Admin created";
            case 3 -> "Doctor created";
            default -> "Student created";
        };
        return Map.of("message", label);
    }

    public Map<String, Object> addMatrial(Integer id, String name, String code, Integer level) {
        require(id != null, "ID is required");
        require(!isBlank(name), "Name is required");
        require(!isBlank(code), "Code is required");
        require(level != null, "Level is required");
        if (materialRepository.existsByMaterialCode(id)) throw conflict("Material ID already exists");

        Material m = new Material();
        m.setMaterialCode(id);
        m.setName(name.trim());
        m.setCode(code.trim());
        m.setLevel(level);
        Material saved = materialRepository.save(m);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Material created");
        res.put("matrial", resolver.materialView(saved));
        return res;
    }

    public Map<String, Object> addMatrialToDoctor(Integer mId, Integer dId) {
        require(mId != null, "mID is required");
        require(dId != null, "dID is required");
        Material material = findMaterialByCode(mId);
        User doctor = requireRoleUser(dId, 3, "Doctor not found");
        if (doctorMaterialRepository.existsByDoctorIdAndMaterialId(doctor.getId(), material.getId())) {
            throw conflict("Material already assigned to doctor");
        }
        doctorMaterialRepository.save(new DoctorMaterial(doctor, material));
        return Map.of("message", "Material assigned to doctor");
    }

    public Map<String, Object> addMatrialToOneStudent(Integer mId, Integer sId) {
        require(mId != null, "mID is required");
        require(sId != null, "sID is required");
        Material material = findMaterialByCode(mId);
        User student = requireRoleUser(sId, 4, "Student not found");
        if (studentMaterialRepository.existsByStudentIdAndMaterialId(student.getId(), material.getId())) {
            throw conflict("Material already assigned to student");
        }
        studentMaterialRepository.save(new StudentMaterial(student, material));
        return Map.of("message", "Material assigned to student");
    }

    public Map<String, Object> removeMatrialFromOneStudent(Integer mId, Integer sId) {
        require(mId != null, "mID is required");
        require(sId != null, "sID is required");
        Material material = findMaterialByCode(mId);
        User student = requireRoleUser(sId, 4, "Student not found");
        if (!studentMaterialRepository.existsByStudentIdAndMaterialId(student.getId(), material.getId())) {
            throw notFound("Material is not assigned to this student");
        }
        studentMaterialRepository.deleteByStudentIdAndMaterialId(student.getId(), material.getId());
        return Map.of("message", "Material removed from student");
    }

    public Map<String, Object> addMatrialToAllStudents(Integer mId, Integer level) {
        require(mId != null, "mID is required");
        require(level != null, "sLv is required");
        Material material = findMaterialByCode(mId);
        List<User> students = userRepository.findByRoleAndLevel(4, level);
        int modified = 0;
        for (User s : students) {
            if (!studentMaterialRepository.existsByStudentIdAndMaterialId(s.getId(), material.getId())) {
                studentMaterialRepository.save(new StudentMaterial(s, material));
                modified++;
            }
        }
        return Map.of("message", "Material assigned to level students",
                "matchedCount", students.size(), "modifiedCount", modified);
    }

    private Material findMaterialByCode(Integer code) {
        return materialRepository.findByMaterialCode(code)
                .orElseThrow(() -> notFound("Material not found"));
    }

    private User requireRoleUser(Integer code, int role, String message) {
        User u = resolver.requireUser(code, message);
        if (!Integer.valueOf(role).equals(u.getRole())) throw notFound(message);
        return u;
    }

    private void require(boolean cond, String message) { if (!cond) throw new ApiException(HttpStatus.BAD_REQUEST, message); }
    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private ApiException conflict(String msg) { return new ApiException(HttpStatus.CONFLICT, msg); }
    private ApiException notFound(String msg) { return new ApiException(HttpStatus.NOT_FOUND, msg); }
}
