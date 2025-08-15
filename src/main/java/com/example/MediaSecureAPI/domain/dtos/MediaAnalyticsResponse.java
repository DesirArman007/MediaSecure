package com.example.MediaSecureAPI.domain.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MediaAnalyticsResponse {
    private long totalViews;
    private long uniqueIps;
    private Map<String, Long> viewsPerDay;
}
