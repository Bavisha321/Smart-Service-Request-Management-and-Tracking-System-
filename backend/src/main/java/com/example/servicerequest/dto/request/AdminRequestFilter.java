package com.example.servicerequest.dto.request;

import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Status;

public record AdminRequestFilter(
        Status status,
        Priority priority,
        Category category,
        Long assignedToId,
        Long customerId,
        boolean unassigned,
        boolean overdue,
        String search
) {
}