package com.example.servicerequest.dto.response;

import java.util.Map;

public record WorkerDashboardResponse(
        long totalAssigned,
        long activeRequests,
        long completedRequests,
        long overdueRequests,
        Map<String, Long> requestsByStatus
) {
}