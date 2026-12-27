package com.qr.attendants.service;

import com.qr.attendants.exception.ApiException;
import com.qr.attendants.model.User;
import com.qr.attendants.repository.UserRepository;
import com.qr.attendants.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final EntityResolver resolver;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, EntityResolver resolver,
                       PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.resolver = resolver;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(String email, String password) {
        if (resolver.isBlank(email) || resolver.isBlank(password)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email and Password are required");
        }
        User user = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        if (user.getRole() == null || user.getRole() < 1 || user.getRole() > 4) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "You are not authorized");
        }
        user.setLoggedIn(true);
        userRepository.save(user);

        Map<String, Object> profile = sanitize(user);
        profile.put("token", jwtUtil.generateToken(user.getUserCode(), user.getEmail(), user.getRole()));
        profile.put("message", "Login successful");
        return profile;
    }

    public Map<String, Object> logout(Integer userId) {
        User user = resolver.requireUser(userId, "User not found");
        user.setLoggedIn(false);
        userRepository.save(user);
        return Map.of("message", "Logout successful");
    }

    public Map<String, Object> changePassword(Integer userId, String oldPassword, String newPassword, String cPassword) {
        if (userId == null) throw new ApiException(HttpStatus.BAD_REQUEST, "ID is required");
        if (resolver.isBlank(oldPassword) || resolver.isBlank(newPassword) || resolver.isBlank(cPassword)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "oldPassword, newPassword and cPassword are required");
        }
        if (!newPassword.equals(cPassword)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }
        if (newPassword.length() < 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "New password must be at least 6 characters");
        }
        User user = resolver.requireUser(userId, "User not found");
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return Map.of("message", "Password updated successfully");
    }

    /** Login/profile response without password fields, retaining legacy field names. */
    private Map<String, Object> sanitize(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("_id", String.valueOf(u.getId()));
        m.put("ID", u.getUserCode());
        m.put("Name", u.getName());
        m.put("Email", u.getEmail());
        if (Integer.valueOf(4).equals(u.getRole())) {
            m.put("Level", u.getLevel());
            m.put("Subjects", resolver.subjectsOf(u));
        } else if (Integer.valueOf(3).equals(u.getRole())) {
            m.put("matrials", resolver.matrialsOf(u));
            m.put("Subjects", resolver.subjectsOf(u));
        }
        m.put("Role", u.getRole());
        m.put("LogedIn", u.getLoggedIn());
        m.put("createdAt", u.getCreatedAt());
        m.put("updatedAt", u.getUpdatedAt());
        return m;
    }
}
