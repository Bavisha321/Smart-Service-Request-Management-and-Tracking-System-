package com.example.servicerequest.dto.response;

import java.time.LocalDateTime;

public record FeedbackResponse(
        Long id,
        Long requestId,
        String requestTitle,
        Long customerId,
        String customerName,
        int rating,
        String comments,
        LocalDateTime createdAt
) {
}