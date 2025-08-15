package com.example.MediaSecureAPI.repository;

import com.example.MediaSecureAPI.domain.entity.MediaAsset;
import com.example.MediaSecureAPI.domain.entity.MediaViewLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MediaViewLogRepository extends JpaRepository<MediaViewLog , UUID> {

    List<MediaViewLog> findByMedia(MediaAsset media);
}
