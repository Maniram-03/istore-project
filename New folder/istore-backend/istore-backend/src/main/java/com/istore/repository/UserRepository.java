package com.istore.repository;

import com.istore.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Email-ஆல் user find பண்ண
    Optional<User> findByEmail(String email);

    Optional<User> findByResetToken(String resetToken);

    // Email already exists-ஆ check பண்ண
    boolean existsByEmail(String email);

    // Phone already exists-ஆ check பண்ண
    boolean existsByPhone(String phone);
}
