package com.example.MediaSecureAPI.domain.dtos;

import jakarta.persistence.*;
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
public class AdminUserDto {

    private UUID id;

    private String email;

    private String hashedPassword;

    private LocalDateTime createdAt;
}
