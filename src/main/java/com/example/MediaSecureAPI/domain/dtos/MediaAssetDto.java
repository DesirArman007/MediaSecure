package com.example.MediaSecureAPI.domain.dtos;

import com.example.MediaSecureAPI.domain.entity.MediaType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MediaAssetDto {

    private UUID id;

    private String title;

    private MediaType type;

    private String file_url;

    private LocalDateTime created_at;
}
