package com.qr.attendants.repository;

import com.qr.attendants.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUserId(Integer userId);
    Optional<User> findByEmail(String email);
    boolean existsByUserId(Integer userId);
}
