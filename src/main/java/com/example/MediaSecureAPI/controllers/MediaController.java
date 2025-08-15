package com.example.MediaSecureAPI.controllers;

import com.example.MediaSecureAPI.domain.dtos.MediaAnalyticsResponse;
import com.example.MediaSecureAPI.domain.entity.MediaAsset;
import com.example.MediaSecureAPI.domain.entity.MediaType;
import com.example.MediaSecureAPI.service.MediaAnalyticsService;
import com.example.MediaSecureAPI.service.MediaService;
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
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/media")
public class MediaController {

    private final MediaService mediaService;
    private final MediaAnalyticsService mediaAnalyticsService;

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
        // Decode token
        String decoded = new String(Base64.getUrlDecoder().decode(token));
        String[] parts = decoded.split(":");
        if (parts.length != 2) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        String filePath = parts[0];
        long expiryMillis = Long.parseLong(parts[1]);

        // Check expiry
        if (Instant.now().toEpochMilli() > expiryMillis) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }

        // Load file
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource fileResource = new FileSystemResource(path);

        // Return as downloadable/streamable content
        return ResponseEntity.ok()
                .body(fileResource);
    }


    @PostMapping(path ="/{id}/view")
    public ResponseEntity<String> logView(@PathVariable UUID id,  HttpServletRequest request){
        String ip = getClientIp(request);
        mediaAnalyticsService.logViewToMedia(id, ip);

        return ResponseEntity.ok("View logged successfully");
    }

    private String getClientIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];    }

    @GetMapping(path = "/{id}/analytics")
    public ResponseEntity<MediaAnalyticsResponse> getAnalytics(@PathVariable UUID id) {
        MediaAnalyticsResponse analytics = mediaAnalyticsService.getAnalytics(id);
        return ResponseEntity.ok(analytics);
    }



}
