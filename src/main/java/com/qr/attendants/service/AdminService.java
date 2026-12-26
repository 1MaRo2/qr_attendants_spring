package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.*;
import com.qr.attendants.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final DoctorRepository doctorRepository;
    private final AdminRepository adminRepository;
    private final SuperAdminRepository superAdminRepository;
    private final MatrialRepository matrialRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, StudentRepository studentRepository, DoctorRepository doctorRepository,
                        AdminRepository adminRepository, SuperAdminRepository superAdminRepository,
                        MatrialRepository matrialRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.doctorRepository = doctorRepository;
        this.adminRepository = adminRepository;
        this.superAdminRepository = superAdminRepository;
        this.matrialRepository = matrialRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Map<String, Object> addAdmin(Integer id, String name, String email, String rawPassword) {
        require(id != null, "ID is required");
        require(!isBlank(name), "Name is required");
        require(!isBlank(email), "Email is required");
        require(!isBlank(rawPassword), "Password is required");
        if (adminRepository.existsByAdminId(id) || userRepository.existsByUserId(id)) throw conflict("ID already exists");
        if (userRepository.findByEmail(email).isPresent()) throw conflict("Email already exists");
        Instant now = Instant.now();
        String pw = passwordEncoder.encode(rawPassword);
        Admin a = new Admin();
        a.setAdminId(id); a.setName(name.trim()); a.setEmail(email.trim()); a.setPassword(pw); a.setRole(2); a.setLoggedIn(false);
        a.setCreatedAt(now); a.setUpdatedAt(now);
        adminRepository.save(a);
        saveUser(id, email.trim(), pw, 2, now);
        return Map.of("message", "Admin created");
    }

    public Map<String, Object> addSuperAdmin(Integer id, String name, String email, String rawPassword) {
        require(id != null, "ID is required");
        require(!isBlank(name), "Name is required");
        require(!isBlank(email), "Email is required");
        require(!isBlank(rawPassword), "Password is required");
        if (superAdminRepository.existsBySuperAdminId(id) || userRepository.existsByUserId(id)) throw conflict("ID already exists");
        if (userRepository.findByEmail(email).isPresent()) throw conflict("Email already exists");
        Instant now = Instant.now();
        String pw = passwordEncoder.encode(rawPassword);
        SuperAdmin sa = new SuperAdmin();
        sa.setSuperAdminId(id); sa.setName(name.trim()); sa.setEmail(email.trim()); sa.setPassword(pw); sa.setRole(1); sa.setLoggedIn(false);
        sa.setCreatedAt(now); sa.setUpdatedAt(now);
        superAdminRepository.save(sa);
        saveUser(id, email.trim(), pw, 1, now);
        return Map.of("message", "Super admin created");
    }

    public Map<String, Object> addStudent(Integer id, String name, String email, Integer level, List<String> subjects, String rawPassword) {
        require(id != null, "ID is required");
        require(!isBlank(name), "Name is required");
        require(!isBlank(email), "Email is required");
        require(level != null, "Level is required");
        require(!isBlank(rawPassword), "Password is required");
        if (studentRepository.existsByStudentId(id) || userRepository.existsByUserId(id)) throw conflict("ID already exists");
        if (userRepository.findByEmail(email).isPresent()) throw conflict("Email already exists");
        Instant now = Instant.now();
        String pw = passwordEncoder.encode(rawPassword);
        Student s = new Student();
        s.setStudentId(id); s.setName(name.trim()); s.setEmail(email.trim()); s.setLevel(level); s.setPassword(pw);
        s.setSubjects(subjects != null ? new ArrayList<>(subjects) : new ArrayList<>());
        s.setRole(4); s.setLoggedIn(false); s.setCreatedAt(now); s.setUpdatedAt(now);
        studentRepository.save(s);
        saveUser(id, email.trim(), pw, 4, now);
        return Map.of("message", "Student created");
    }

    public Map<String, Object> addDoctor(Integer id, String name, String email, List<Integer> matrials, List<String> subjects, String rawPassword) {
        require(id != null, "ID is required");
        require(!isBlank(name), "Name is required");
        require(!isBlank(email), "Email is required");
        require(!isBlank(rawPassword), "Password is required");
        if (doctorRepository.existsByDoctorId(id) || userRepository.existsByUserId(id)) throw conflict("ID already exists");
        if (userRepository.findByEmail(email).isPresent()) throw conflict("Email already exists");
        Instant now = Instant.now();
        String pw = passwordEncoder.encode(rawPassword);
        Doctor d = new Doctor();
        d.setDoctorId(id); d.setName(name.trim()); d.setEmail(email.trim()); d.setPassword(pw);
        d.setMatrials(matrials != null ? new ArrayList<>(matrials) : new ArrayList<>());
        d.setSubjects(subjects != null ? new ArrayList<>(subjects) : new ArrayList<>());
        d.setRole(3); d.setLoggedIn(false); d.setCreatedAt(now); d.setUpdatedAt(now);
        doctorRepository.save(d);
        saveUser(id, email.trim(), pw, 3, now);
        return Map.of("message", "Doctor created");
    }

    public Map<String, Object> addMatrial(Integer id, String name, String code, Integer level) {
        require(id != null, "ID is required");
        require(!isBlank(name), "Name is required");
        require(!isBlank(code), "Code is required");
        require(level != null, "Level is required");
        if (matrialRepository.existsByMaterialId(id)) throw conflict("Material ID already exists");
        Instant now = Instant.now();
        Matrial m = new Matrial();
        m.setMaterialId(id); m.setName(name.trim()); m.setCode(code.trim()); m.setLevel(level);
        m.setTopics(new ArrayList<>()); m.setCreatedAt(now); m.setUpdatedAt(now);
        Matrial saved = matrialRepository.save(m);
        return Map.of("message", "Material created", "matrial", saved);
    }

    public Map<String, Object> addMatrialToDoctor(Integer mId, Integer dId) {
        require(mId != null, "mID is required");
        require(dId != null, "dID is required");
        Matrial matrial = matrialRepository.findByMaterialId(mId).orElseThrow(() -> notFound("Material not found"));
        Doctor doctor = doctorRepository.findByDoctorId(dId).orElseThrow(() -> notFound("Doctor not found"));
        String subjectKey = String.valueOf(mId);
        List<String> subjects = doctor.getSubjects() == null ? new ArrayList<>() : new ArrayList<>(doctor.getSubjects());
        if (subjects.contains(subjectKey)) throw conflict("Material already assigned to doctor");
        subjects.add(subjectKey);
        doctor.setSubjects(subjects);
        doctor.setUpdatedAt(Instant.now());
        doctorRepository.save(doctor);
        return Map.of("message", "Material assigned to doctor");
    }

    public Map<String, Object> addMatrialToOneStudent(Integer mId, Integer sId) {
        require(mId != null, "mID is required");
        require(sId != null, "sID is required");
        Matrial matrial = matrialRepository.findByMaterialId(mId).orElseThrow(() -> notFound("Material not found"));
        Student student = studentRepository.findByStudentId(sId).orElseThrow(() -> notFound("Student not found"));
        String subjectKey = String.valueOf(mId);
        List<String> subjects = student.getSubjects() == null ? new ArrayList<>() : new ArrayList<>(student.getSubjects());
        if (subjects.contains(subjectKey)) throw conflict("Material already assigned to student");
        subjects.add(subjectKey);
        student.setSubjects(subjects);
        student.setUpdatedAt(Instant.now());
        studentRepository.save(student);
        return Map.of("message", "Material assigned to student");
    }

    public Map<String, Object> removeMatrialFromOneStudent(Integer mId, Integer sId) {
        require(mId != null, "mID is required");
        require(sId != null, "sID is required");
        matrialRepository.findByMaterialId(mId).orElseThrow(() -> notFound("Material not found"));
        Student student = studentRepository.findByStudentId(sId).orElseThrow(() -> notFound("Student not found"));
        String subjectKey = String.valueOf(mId);
        List<String> subjects = student.getSubjects() == null ? new ArrayList<>() : new ArrayList<>(student.getSubjects());
        if (!subjects.contains(subjectKey)) throw notFound("Material is not assigned to this student");
        subjects.remove(subjectKey);
        student.setSubjects(subjects);
        student.setUpdatedAt(Instant.now());
        studentRepository.save(student);
        return Map.of("message", "Material removed from student");
    }

    public Map<String, Object> addMatrialToAllStudents(Integer mId, Integer level) {
        require(mId != null, "mID is required");
        require(level != null, "sLv is required");
        matrialRepository.findByMaterialId(mId).orElseThrow(() -> notFound("Material not found"));
        String subjectKey = String.valueOf(mId);
        List<Student> students = studentRepository.findByLevel(level);
        int modified = 0;
        for (Student s : students) {
            List<String> subs = s.getSubjects() == null ? new ArrayList<>() : new ArrayList<>(s.getSubjects());
            if (!subs.contains(subjectKey)) {
                subs.add(subjectKey);
                s.setSubjects(subs);
                s.setUpdatedAt(Instant.now());
                studentRepository.save(s);
                modified++;
            }
        }
        return Map.of("message", "Material assigned to level students", "matchedCount", students.size(), "modifiedCount", modified);
    }

    private void saveUser(Integer id, String email, String encodedPassword, int role, Instant now) {
        if (userRepository.existsByUserId(id)) return;
        User u = new User();
        u.setUserId(id); u.setEmail(email); u.setPassword(encodedPassword); u.setRole(role);
        u.setCreatedAt(now); u.setUpdatedAt(now);
        userRepository.save(u);
    }

    private void require(boolean cond, String message) { if (!cond) throw new ApiException(HttpStatus.BAD_REQUEST, message); }
    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private ApiException conflict(String msg) { return new ApiException(HttpStatus.CONFLICT, msg); }
    private ApiException notFound(String msg) { return new ApiException(HttpStatus.NOT_FOUND, msg); }
}
