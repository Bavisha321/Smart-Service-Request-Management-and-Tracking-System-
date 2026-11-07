package com.example.servicerequest.mapper;

import com.example.servicerequest.dto.response.RequestHistoryResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.RequestHistory;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.enums.Status;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

public final class ServiceRequestMapper {

    private static final Set<Status> FINISHED =
            EnumSet.of(Status.RESOLVED, Status.CLOSED, Status.CANCELLED);

    private ServiceRequestMapper() {
    }

    public static ServiceRequestResponse toResponse(ServiceRequest request) {
        boolean overdue = request.getDueDate() != null
                && request.getDueDate().isBefore(LocalDateTime.now())
                && !FINISHED.contains(request.getStatus());

        return new ServiceRequestResponse(
                request.getId(),
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getPriority(),
                request.getStatus(),
                request.getCustomer().getId(),
                request.getCustomer().getFullName(),
                request.getAssignedTo() == null ? null : request.getAssignedTo().getId(),
                request.getAssignedTo() == null ? null : request.getAssignedTo().getFullName(),
                request.getDueDate(),
                request.getResolutionNotes(),
                overdue,
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }

    public static RequestHistoryResponse toHistoryResponse(RequestHistory history) {
        return new RequestHistoryResponse(
                history.getId(),
                history.getOldStatus(),
                history.getNewStatus(),
                history.getChangedBy().getFullName(),
                history.getNote(),
                history.getCreatedAt()
        );
    }
}