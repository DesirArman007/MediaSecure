package com.example.MediaSecureAPI.service;

import com.example.MediaSecureAPI.domain.entity.MediaAsset;
import com.example.MediaSecureAPI.domain.entity.MediaType;
import com.example.MediaSecureAPI.repository.MediaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService {

    private final MediaRepository mediaRepository;
    private final Path uploadDir = Paths.get("uploads");


    public MediaAsset addMedia(String title, MediaType type, MultipartFile file) throws IOException {
        Files.createDirectories(uploadDir);

        // Sanitize original filename to avoid path injection
        String originalFileName = Path.of(file.getOriginalFilename()).getFileName().toString();
        String fileName = UUID.randomUUID() + "_" + originalFileName;

        Path filePath = uploadDir.resolve(fileName);
        Files.write(filePath, file.getBytes());

        // Save relative path instead of absolute server path
        String storedPath = "uploads/" + fileName;

        MediaAsset media = MediaAsset.builder()
                .title(title)
                .type(type)
                .file_url(storedPath)
                .build();

        return mediaRepository.save(media);
    }


    public String getSecureStreamUrl(UUID mediaId) {
        MediaAsset media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new RuntimeException("Media not found"));

        // Expiry time = now + 10 min
        Instant expiryTime = Instant.now().plus(10, ChronoUnit.MINUTES);

        String tokenData = media.getFile_url() + ":" + expiryTime.toEpochMilli();
        String token = Base64.getUrlEncoder().encodeToString(tokenData.getBytes());

        // Full link
        return "http://localhost:8080/stream?token=" + token;
    }

}
