package com.example.servicerequest.dto.response;

import java.util.Map;

public record CustomerDashboardResponse(
        long totalRequests,
        long openRequests,
        long overdueRequests,
        Map<String, Long> requestsByStatus
) {
}