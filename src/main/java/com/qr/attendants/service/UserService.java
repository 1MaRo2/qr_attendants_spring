package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.*;
import com.qr.attendants.repository.*;
import com.qr.attendants.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final SuperAdminRepository superAdminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, StudentRepository studentRepository, DoctorRepository doctorRepository,
                       AdminRepository adminRepository, SuperAdminRepository superAdminRepository,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.doctorRepository = doctorRepository;
        this.adminRepository = adminRepository;
        this.superAdminRepository = superAdminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(String email, String password) {
        if (isBlank(email) || isBlank(password)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email and Password are required");
        }
        User user = userRepository.findByEmail(email.trim()).orElse(null);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        Integer role = user.getRole();
        Integer uid = user.getUserId();
        Instant now = Instant.now();
        Map<String, Object> profile;
        if (role == 4) {
            Student s = studentRepository.findByStudentId(uid).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "You are not authorized"));
            s.setLoggedIn(true); s.setUpdatedAt(now); profile = sanitize(studentRepository.save(s));
        } else if (role == 3) {
            Doctor d = doctorRepository.findByDoctorId(uid).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "You are not authorized"));
            d.setLoggedIn(true); d.setUpdatedAt(now); profile = sanitize(doctorRepository.save(d));
        } else if (role == 2) {
            Admin a = adminRepository.findByAdminId(uid).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "You are not authorized"));
            a.setLoggedIn(true); a.setUpdatedAt(now); profile = sanitize(adminRepository.save(a));
        } else if (role == 1) {
            SuperAdmin sa = superAdminRepository.findBySuperAdminId(uid).orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "You are not authorized"));
            sa.setLoggedIn(true); sa.setUpdatedAt(now); profile = sanitize(superAdminRepository.save(sa));
        } else {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "You are not authorized");
        }
        String token = jwtUtil.generateToken(uid, user.getEmail(), role);
        profile.put("token", token);
        profile.put("message", "Login successful");
        return profile;
    }

    public Map<String, Object> logout(Integer userId) {
        if (userId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "ID is required");
        User user = userRepository.findByUserId(userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        Integer role = user.getRole();
        Instant now = Instant.now();
        if (role == 4) {
            Student s = studentRepository.findByStudentId(userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
            s.setLoggedIn(false); s.setUpdatedAt(now); studentRepository.save(s);
        } else if (role == 3) {
            Doctor d = doctorRepository.findByDoctorId(userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
            d.setLoggedIn(false); d.setUpdatedAt(now); doctorRepository.save(d);
        } else if (role == 2) {
            Admin a = adminRepository.findByAdminId(userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
            a.setLoggedIn(false); a.setUpdatedAt(now); adminRepository.save(a);
        } else if (role == 1) {
            SuperAdmin sa = superAdminRepository.findBySuperAdminId(userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
            sa.setLoggedIn(false); sa.setUpdatedAt(now); superAdminRepository.save(sa);
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown role");
        }
        return Map.of("message", "Logout successful");
    }

    public Map<String, Object> changePassword(Integer userId, String oldPassword, String newPassword, String cPassword) {
        if (userId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "ID is required");
        if (isBlank(oldPassword) || isBlank(newPassword) || isBlank(cPassword)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "oldPassword, newPassword and cPassword are required");
        }
        if (!newPassword.equals(cPassword)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }
        if (newPassword.length() < 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "New password must be at least 6 characters");
        }
        User user = userRepository.findByUserId(userId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Old password is incorrect");
        }
        String encoded = passwordEncoder.encode(newPassword);
        Instant now = Instant.now();
        user.setPassword(encoded);
        user.setUpdatedAt(now);
        userRepository.save(user);

        Integer role = user.getRole();
        if (role == 4) {
            studentRepository.findByStudentId(userId).ifPresent(s -> { s.setPassword(encoded); s.setUpdatedAt(now); studentRepository.save(s); });
        } else if (role == 3) {
            doctorRepository.findByDoctorId(userId).ifPresent(d -> { d.setPassword(encoded); d.setUpdatedAt(now); doctorRepository.save(d); });
        } else if (role == 2) {
            adminRepository.findByAdminId(userId).ifPresent(a -> { a.setPassword(encoded); a.setUpdatedAt(now); adminRepository.save(a); });
        } else if (role == 1) {
            superAdminRepository.findBySuperAdminId(userId).ifPresent(sa -> { sa.setPassword(encoded); sa.setUpdatedAt(now); superAdminRepository.save(sa); });
        }
        return Map.of("message", "Password updated successfully");
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    // Remove password from API responses (safer than original, keeps rest of shape)
    private Map<String, Object> sanitize(Student s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("_id", s.getId()); m.put("ID", s.getStudentId()); m.put("Name", s.getName()); m.put("Email", s.getEmail());
        m.put("Level", s.getLevel()); m.put("Role", s.getRole()); m.put("Subjects", s.getSubjects());
        m.put("LogedIn", s.getLoggedIn()); m.put("createdAt", s.getCreatedAt()); m.put("updatedAt", s.getUpdatedAt());
        return m;
    }
    private Map<String, Object> sanitize(Doctor d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("_id", d.getId()); m.put("ID", d.getDoctorId()); m.put("Name", d.getName()); m.put("Email", d.getEmail());
        m.put("matrials", d.getMatrials()); m.put("Role", d.getRole()); m.put("Subjects", d.getSubjects());
        m.put("LogedIn", d.getLoggedIn()); m.put("createdAt", d.getCreatedAt()); m.put("updatedAt", d.getUpdatedAt());
        return m;
    }
    private Map<String, Object> sanitize(Admin a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("_id", a.getId()); m.put("ID", a.getAdminId()); m.put("Name", a.getName()); m.put("Email", a.getEmail());
        m.put("Role", a.getRole()); m.put("LogedIn", a.getLoggedIn()); m.put("createdAt", a.getCreatedAt()); m.put("updatedAt", a.getUpdatedAt());
        return m;
    }
    private Map<String, Object> sanitize(SuperAdmin sa) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("_id", sa.getId()); m.put("ID", sa.getSuperAdminId()); m.put("Name", sa.getName()); m.put("Email", sa.getEmail());
        m.put("Role", sa.getRole()); m.put("LogedIn", sa.getLoggedIn()); m.put("createdAt", sa.getCreatedAt()); m.put("updatedAt", sa.getUpdatedAt());
        return m;
    }
}
