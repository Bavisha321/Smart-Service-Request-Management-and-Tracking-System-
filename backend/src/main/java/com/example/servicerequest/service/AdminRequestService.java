package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.mapper.ServiceRequestMapper;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminRequestService {

    private static final Set<Status> FINISHED =
            EnumSet.of(Status.RESOLVED, Status.CLOSED, Status.CANCELLED);

    private final UserRepository userRepository;
    private final ServiceRequestRepository requestRepository;
    private final RequestHistoryService historyService;

    @Transactional(readOnly = true)
    public ServiceRequestDetailResponse getRequest(Long id) {
        return historyService.detail(findRequest(id));
    }

    @Transactional
    public ServiceRequestResponse assign(String adminEmail, Long id, Long workerId) {
        User admin = getUser(adminEmail);
        ServiceRequest request = findRequest(id);

        Status oldStatus = request.getStatus();
        if (oldStatus != Status.PENDING && oldStatus != Status.ASSIGNED) {
            throw new BadRequestException(
                    "Only PENDING or ASSIGNED requests can be assigned. Current status: " + oldStatus);
        }

        User worker = userRepository.findById(workerId)
                .orElseThrow(() -> new ResourceNotFoundException("Worker not found"));
        if (worker.getRole() != Role.WORKER) {
            throw new BadRequestException("Selected user is not a worker");
        }
        if (!worker.isActive()) {
            throw new BadRequestException("Selected worker is deactivated");
        }

        User previous = request.getAssignedTo();
        if (previous != null && previous.getId().equals(worker.getId())) {
            throw new BadRequestException("Request is already assigned to this worker");
        }

        request.setAssignedTo(worker);
        request.setStatus(Status.ASSIGNED);
        ServiceRequest saved = requestRepository.save(request);

        String note = (previous == null)
                ? "Assigned to " + worker.getFullName()
                : "Reassigned from " + previous.getFullName() + " to " + worker.getFullName();
        historyService.record(saved, admin, oldStatus, Status.ASSIGNED, note);

        return ServiceRequestMapper.toResponse(saved);
    }

    @Transactional
    public ServiceRequestResponse changePriority(String adminEmail, Long id, Priority priority) {
        User admin = getUser(adminEmail);
        ServiceRequest request = findRequest(id);

        if (FINISHED.contains(request.getStatus())) {
            throw new BadRequestException(
                    "Priority cannot be changed once a request is resolved, closed or cancelled");
        }
        Priority oldPriority = request.getPriority();
        if (oldPriority == priority) {
            throw new BadRequestException("Request already has priority " + priority);
        }

        request.setPriority(priority);
        request.setDueDate(request.getCreatedAt().plusDays(dueDays(priority)));
        ServiceRequest saved = requestRepository.save(request);

        Status status = saved.getStatus();
        historyService.record(saved, admin, status, status,
                "Priority changed from " + oldPriority + " to " + priority);

        return ServiceRequestMapper.toResponse(saved);
    }

    @Transactional
    public ServiceRequestResponse cancel(String adminEmail, Long id, String reason) {
        User admin = getUser(adminEmail);
        ServiceRequest request = findRequest(id);

        Status oldStatus = request.getStatus();
        StatusTransitions.require(oldStatus, Status.CANCELLED);

        request.setStatus(Status.CANCELLED);
        ServiceRequest saved = requestRepository.save(request);
        historyService.record(saved, admin, oldStatus, Status.CANCELLED,
                "Cancelled by admin: " + reason.trim());

        return ServiceRequestMapper.toResponse(saved);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ServiceRequest findRequest(Long id) {
        return requestRepository.findWithPartiesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found"));
    }

    // Same rule as when a request is created (kept here to avoid editing more files for now)
    private int dueDays(Priority priority) {
        return switch (priority) {
            case CRITICAL -> 1;
            case HIGH -> 2;
            case MEDIUM -> 5;
            case LOW -> 7;
        };
    }
}