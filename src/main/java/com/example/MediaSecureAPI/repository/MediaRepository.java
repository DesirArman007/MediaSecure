package com.example.MediaSecureAPI.repository;

import com.example.MediaSecureAPI.domain.entity.MediaAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MediaRepository extends JpaRepository<MediaAsset, UUID> {
    Optional<MediaAsset> findById(UUID id);
}
