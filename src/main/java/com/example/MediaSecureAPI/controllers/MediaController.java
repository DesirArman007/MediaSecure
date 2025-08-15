package com.example.MediaSecureAPI.controllers;

import com.example.MediaSecureAPI.domain.dtos.MediaAnalyticsResponse;
import com.example.MediaSecureAPI.domain.entity.MediaAsset;
import com.example.MediaSecureAPI.domain.entity.MediaType;
import com.example.MediaSecureAPI.service.MediaAnalyticsService;
import com.example.MediaSecureAPI.service.MediaService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/media")
public class MediaController {

    private final MediaService mediaService;
    private final MediaAnalyticsService mediaAnalyticsService;

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private Bucket resolveBucket(String userId) {
        return buckets.computeIfAbsent(userId, id -> Bucket4j.builder()
                .addLimit(Bandwidth.simple(5, Duration.ofMinutes(1)))
                .build());
    }

    @PostMapping
    public ResponseEntity<MediaAsset> uploadMedia(
            @RequestParam("title") String title,
            @RequestParam("type") MediaType type,
            @RequestParam("file") MultipartFile file) {
        try {
            MediaAsset newMedia = mediaService.addMedia(title, type, file);
            return new ResponseEntity<>(newMedia, HttpStatus.CREATED);
        } catch (IOException e) {
            // Log the exception for debugging
            e.printStackTrace();
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}/stream-url")
    public ResponseEntity<String> getStreamUrl(@PathVariable UUID id) {
        String secureUrl = mediaService.getSecureStreamUrl(id);
        return ResponseEntity.ok(secureUrl);
    }

    @GetMapping("/stream")
    public ResponseEntity<Resource> streamMedia(@RequestParam String token) throws IOException {
        String decoded = new String(Base64.getUrlDecoder().decode(token));
        String[] parts = decoded.split(":");
        if (parts.length != 2) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String filePath = parts[0];
        long expiryMillis = Long.parseLong(parts[1]);

        if (Instant.now().toEpochMilli() > expiryMillis) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource fileResource = new FileSystemResource(path);

        return ResponseEntity.ok()
                .body(fileResource);
    }


    @PostMapping(path ="/{id}/view")
    public ResponseEntity<String> addView(@PathVariable UUID id,  HttpServletRequest request, @RequestHeader("userId") String userId){
        Bucket bucket = resolveBucket(userId);

        if (!bucket.tryConsume(1)) {
            // If limit exceeded, return 429
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Rate limit exceeded. Try again later.");
        }

        String ip = getClientIp(request);
        mediaAnalyticsService.logViewToMedia(id, ip);

        return ResponseEntity.ok("View logged successfully");
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }



    @GetMapping(path = "/{id}/analytics")
    public ResponseEntity<MediaAnalyticsResponse> getAnalytics(@PathVariable UUID id) {
        MediaAnalyticsResponse analytics = mediaAnalyticsService.getAnalytics(id);
        return ResponseEntity.ok(analytics);
    }



}
