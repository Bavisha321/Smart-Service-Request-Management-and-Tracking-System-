package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.ServiceRequestCreateRequest;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.RequestHistoryResponse;
import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.RequestHistory;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.mapper.ServiceRequestMapper;
import com.example.servicerequest.repository.RequestHistoryRepository;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomerRequestService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Set<Status> CANCELLABLE = EnumSet.of(Status.PENDING, Status.ASSIGNED);

    private final UserRepository userRepository;
    private final ServiceRequestRepository requestRepository;
    private final RequestHistoryRepository historyRepository;

    @Transactional
    public ServiceRequestResponse createRequest(String email, ServiceRequestCreateRequest dto) {
        User customer = getUser(email);

        ServiceRequest request = ServiceRequest.builder()
                .title(dto.getTitle().trim())
                .description(dto.getDescription().trim())
                .category(dto.getCategory())
                .priority(dto.getPriority())
                .status(Status.PENDING)
                .customer(customer)
                .dueDate(calculateDueDate(dto.getPriority()))
                .build();

        ServiceRequest saved = requestRepository.save(request);
        writeHistory(saved, customer, null, Status.PENDING, "Request created");

        return ServiceRequestMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ServiceRequestResponse> listMyRequests(String email, Status status,
                                                               Category category, Priority priority,
                                                               String search, int page, int size) {
        User customer = getUser(email);

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String term = (search == null) ? "" : search.trim();

        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

        Page<ServiceRequestResponse> result = requestRepository
                .searchForCustomer(customer.getId(), status, category, priority, term, pageable)
                .map(ServiceRequestMapper::toResponse);

        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public ServiceRequestDetailResponse getRequest(String email, Long id) {
        ServiceRequest request = findOwnedRequest(getUser(email), id);

        List<RequestHistoryResponse> history = historyRepository
                .findByRequestIdOrderByCreatedAtAscIdAsc(request.getId())
                .stream()
                .map(ServiceRequestMapper::toHistoryResponse)
                .toList();

        return new ServiceRequestDetailResponse(ServiceRequestMapper.toResponse(request), history);
    }

    @Transactional
    public ServiceRequestResponse cancelRequest(String email, Long id, String reason) {
        User customer = getUser(email);
        ServiceRequest request = findOwnedRequest(customer, id);

        Status oldStatus = request.getStatus();
        if (!CANCELLABLE.contains(oldStatus)) {
            throw new BadRequestException("Request cannot be cancelled while its status is " + oldStatus);
        }

        request.setStatus(Status.CANCELLED);
        ServiceRequest saved = requestRepository.save(request);

        String note = (reason == null || reason.isBlank())
                ? "Cancelled by customer"
                : "Cancelled by customer: " + reason.trim();
        writeHistory(saved, customer, oldStatus, Status.CANCELLED, note);

        return ServiceRequestMapper.toResponse(saved);
    }
    @Transactional
    public ServiceRequestResponse closeRequest(String email, Long id) {
        User customer = getUser(email);
        ServiceRequest request = findOwnedRequest(customer, id);

        Status oldStatus = request.getStatus();
        StatusTransitions.require(oldStatus, Status.CLOSED);

        request.setStatus(Status.CLOSED);
        ServiceRequest saved = requestRepository.save(request);
        writeHistory(saved, customer, oldStatus, Status.CLOSED, "Closed by customer");

        return ServiceRequestMapper.toResponse(saved);
    }

    @Transactional
    public ServiceRequestResponse reopenRequest(String email, Long id, String reason) {
        User customer = getUser(email);
        ServiceRequest request = findOwnedRequest(customer, id);

        Status oldStatus = request.getStatus();
        if (oldStatus != Status.RESOLVED) {
            throw new BadRequestException(
                    "Only resolved requests can be reopened. Current status: " + oldStatus);
        }

        request.setStatus(Status.IN_PROGRESS);
        request.setResolutionNotes(null);
        ServiceRequest saved = requestRepository.save(request);
        writeHistory(saved, customer, oldStatus, Status.IN_PROGRESS,
                "Reopened by customer: " + reason.trim());

        return ServiceRequestMapper.toResponse(saved);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ServiceRequest findOwnedRequest(User customer, Long id) {
        return requestRepository.findByIdAndCustomerId(id, customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found"));
    }

    private void writeHistory(ServiceRequest request, User changedBy,
                              Status oldStatus, Status newStatus, String note) {
        historyRepository.save(RequestHistory.builder()
                .request(request)
                .changedBy(changedBy)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .note(note)
                .build());
    }

    private LocalDateTime calculateDueDate(Priority priority) {
        int days = switch (priority) {
            case CRITICAL -> 1;
            case HIGH -> 2;
            case MEDIUM -> 5;
            case LOW -> 7;
        };
        return LocalDateTime.now().plusDays(days);
    }
}