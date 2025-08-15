package com.example.MediaSecureAPI.repository;

import com.example.MediaSecureAPI.domain.entity.AdminUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdminUserRepository extends JpaRepository<AdminUser, UUID> {

    boolean existsByEmail(String email);

    Optional<AdminUser> findByEmail(String email);
}
