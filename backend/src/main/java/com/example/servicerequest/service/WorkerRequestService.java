package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.mapper.ServiceRequestMapper;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WorkerRequestService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Set<Status> WORKING = EnumSet.of(Status.IN_PROGRESS, Status.ON_HOLD);

    private final UserRepository userRepository;
    private final ServiceRequestRepository requestRepository;
    private final RequestHistoryService historyService;

    @Transactional(readOnly = true)
    public PageResponse<ServiceRequestResponse> listAssigned(String email, Status status,
                                                             int page, int size) {
        User worker = getUser(email);

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Direction.ASC, "dueDate").and(Sort.by(Sort.Direction.ASC, "id")));

        Page<ServiceRequestResponse> result = requestRepository
                .searchForWorker(worker.getId(), status, pageable)
                .map(ServiceRequestMapper::toResponse);
        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ServiceRequestDetailResponse getRequest(String email, Long id) {
        User worker = getUser(email);
        return historyService.detail(findAssigned(worker, id));
    }

    @Transactional
    public ServiceRequestResponse accept(String email, Long id) {
        User worker = getUser(email);
        ServiceRequest request = findAssigned(worker, id);

        if (request.getStatus() != Status.ASSIGNED) {
            throw new BadRequestException(
                    "Only assigned requests can be accepted. Current status: " + request.getStatus());
        }
        return change(request, worker, Status.IN_PROGRESS, "Accepted by " + worker.getFullName());
    }

    @Transactional
    public ServiceRequestResponse reject(String email, Long id, String reason) {
        User worker = getUser(email);
        ServiceRequest request = findAssigned(worker, id);

        if (request.getStatus() != Status.ASSIGNED) {
            throw new BadRequestException(
                    "Only assigned requests can be rejected. Current status: " + request.getStatus());
        }
        request.setAssignedTo(null);
        return change(request, worker, Status.PENDING,
                "Rejected by " + worker.getFullName() + ": " + reason.trim());
    }

    @Transactional
    public ServiceRequestResponse updateStatus(String email, Long id, Status target, String note) {
        User worker = getUser(email);
        ServiceRequest request = findAssigned(worker, id);

        if (target != Status.IN_PROGRESS && target != Status.ON_HOLD) {
            throw new BadRequestException("Workers can only set ON_HOLD or IN_PROGRESS here. "
                    + "Use the accept, reject or resolve actions for other changes");
        }
        if (!WORKING.contains(request.getStatus())) {
            throw new BadRequestException(
                    "Status can only be changed while the request is IN_PROGRESS or ON_HOLD. Current status: "
                            + request.getStatus());
        }
        boolean hasNote = note != null && !note.isBlank();
        if (target == Status.ON_HOLD && !hasNote) {
            throw new BadRequestException("A reason is required when putting a request on hold");
        }

        String text;
        if (target == Status.ON_HOLD) {
            text = "Put on hold: " + note.trim();
        } else {
            text = hasNote ? "Resumed work: " + note.trim() : "Resumed work";
        }
        return change(request, worker, target, text);
    }

    @Transactional
    public ServiceRequestResponse addNote(String email, Long id, String note) {
        User worker = getUser(email);
        ServiceRequest request = findAssigned(worker, id);

        Status status = request.getStatus();
        if (!WORKING.contains(status)) {
            throw new BadRequestException(
                    "Progress notes can only be added while the request is IN_PROGRESS or ON_HOLD. Current status: "
                            + status);
        }
        historyService.record(request, worker, status, status, "Progress note: " + note.trim());
        return ServiceRequestMapper.toResponse(request);
    }

    @Transactional
    public ServiceRequestResponse resolve(String email, Long id, String resolutionNotes) {
        User worker = getUser(email);
        ServiceRequest request = findAssigned(worker, id);

        if (request.getStatus() != Status.IN_PROGRESS) {
            throw new BadRequestException(
                    "Only requests that are IN_PROGRESS can be resolved. Current status: " + request.getStatus());
        }
        String notes = resolutionNotes.trim();
        request.setResolutionNotes(notes);
        return change(request, worker, Status.RESOLVED, "Resolved: " + notes);
    }

    private ServiceRequestResponse change(ServiceRequest request, User actor,
                                          Status newStatus, String note) {
        Status oldStatus = request.getStatus();
        StatusTransitions.require(oldStatus, newStatus);

        request.setStatus(newStatus);
        ServiceRequest saved = requestRepository.save(request);
        historyService.record(saved, actor, oldStatus, newStatus, note);
        return ServiceRequestMapper.toResponse(saved);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ServiceRequest findAssigned(User worker, Long id) {
        return requestRepository.findByIdAndAssignedToId(id, worker.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found"));
    }
}