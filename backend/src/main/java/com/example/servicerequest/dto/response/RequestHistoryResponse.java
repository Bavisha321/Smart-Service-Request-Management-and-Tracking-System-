package com.example.servicerequest.dto.response;

import com.example.servicerequest.enums.Status;

import java.time.LocalDateTime;

public record RequestHistoryResponse(
        Long id,
        Status oldStatus,
        Status newStatus,
        String changedByName,
        String note,
        LocalDateTime createdAt
) {
}