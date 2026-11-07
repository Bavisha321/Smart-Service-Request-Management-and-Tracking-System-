package com.example.servicerequest.dto.response;

import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Status;

import java.time.LocalDateTime;

public record ServiceRequestResponse(
        Long id,
        String title,
        String description,
        Category category,
        Priority priority,
        Status status,
        Long customerId,
        String customerName,
        Long assignedToId,
        String assignedToName,
        LocalDateTime dueDate,
        String resolutionNotes,
        boolean overdue,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}