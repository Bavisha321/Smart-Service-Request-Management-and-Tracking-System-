package com.example.servicerequest.dto.response;

import com.example.servicerequest.enums.Role;

import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        Role role,
        boolean active,
        LocalDateTime createdAt
) {
}