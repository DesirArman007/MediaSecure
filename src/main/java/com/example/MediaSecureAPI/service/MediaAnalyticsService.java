package com.example.MediaSecureAPI.service;

import com.example.MediaSecureAPI.domain.dtos.MediaAnalyticsResponse;
import com.example.MediaSecureAPI.domain.entity.MediaAsset;
import com.example.MediaSecureAPI.domain.entity.MediaViewLog;
import com.example.MediaSecureAPI.exception.MediaNotFoundException;
import com.example.MediaSecureAPI.repository.MediaRepository;
import com.example.MediaSecureAPI.repository.MediaViewLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MediaAnalyticsService {

    private final MediaViewLogRepository mediaViewLogRepository;
    private final MediaRepository mediaRepository;


    public void logViewToMedia(UUID id, String ip) {
        MediaAsset media = mediaRepository.findById(id)
                .orElseThrow(() -> new MediaNotFoundException("Media not found with id" + id));

        MediaViewLog log = MediaViewLog.builder()
                .media(media)
                .viewedByIp(ip)
                .timestamp(LocalDate.now().atStartOfDay())
                .build();

        mediaViewLogRepository.save(log);
    }


    public MediaAnalyticsResponse getAnalytics(UUID id) {
        MediaAsset media = mediaRepository.findById(id)
                .orElseThrow(() -> new MediaNotFoundException("Media not found with id" + id));

        List<MediaViewLog> logs = mediaViewLogRepository.findByMedia(media);

        Map<String, Long> viewsPerDay = new TreeMap<>();
        Set<String> uniqueIps = new HashSet<>();

        for (MediaViewLog log : logs) {
            String date = log.getTimestamp().toLocalDate().toString();
            viewsPerDay.put(date, viewsPerDay.getOrDefault(date, 0L) + 1);
            uniqueIps.add(log.getViewedByIp());
        }

        return new MediaAnalyticsResponse(
                logs.size(),
                uniqueIps.size(),
                viewsPerDay
        );

    }
}