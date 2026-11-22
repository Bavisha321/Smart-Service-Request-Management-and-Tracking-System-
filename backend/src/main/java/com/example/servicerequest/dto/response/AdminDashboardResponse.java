package com.example.servicerequest.dto.response;

import java.util.Map;

public record AdminDashboardResponse(
        long totalRequests,
        long awaitingAssignment,
        long overdueRequests,
        Map<String, Long> requestsByStatus,
        Map<String, Long> requestsByPriority,
        Map<String, Long> requestsByCategory,
        Map<String, Long> usersByRole,
        long inactiveUsers,
        long feedbackCount,
        Double averageRating
) {
}