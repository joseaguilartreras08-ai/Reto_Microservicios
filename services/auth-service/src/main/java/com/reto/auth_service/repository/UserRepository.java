package com.reto.auth_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.reto.auth_service.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}