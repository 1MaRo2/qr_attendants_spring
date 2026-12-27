package com.qr.attendants.repository;

import com.qr.attendants.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUserCode(Integer userCode);
    Optional<User> findByEmail(String email);
    boolean existsByUserCode(Integer userCode);
    boolean existsByEmail(String email);
    long countByRole(Integer role);
    List<User> findByRoleAndLevel(Integer role, Integer level);
}
