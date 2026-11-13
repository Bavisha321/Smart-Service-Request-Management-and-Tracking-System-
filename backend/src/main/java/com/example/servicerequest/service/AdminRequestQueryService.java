package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.AdminRequestFilter;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.mapper.ServiceRequestMapper;
import com.example.servicerequest.repository.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminRequestQueryService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Set<String> SORT_FIELDS = Set.of("createdAt", "dueDate", "updatedAt", "id");
    private static final List<Status> FINISHED =
            List.of(Status.RESOLVED, Status.CLOSED, Status.CANCELLED);

    private final ServiceRequestRepository requestRepository;

    @Transactional(readOnly = true)
    public PageResponse<ServiceRequestResponse> search(AdminRequestFilter filter, String sortBy,
                                                       String direction, int page, int size) {
        if (!SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException(
                    "Invalid sortBy. Allowed values: createdAt, dueDate, updatedAt, id");
        }

        Sort.Direction sortDirection;
        if ("asc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(direction)) {
            sortDirection = Sort.Direction.DESC;
        } else {
            throw new BadRequestException("Invalid direction. Allowed values: asc, desc");
        }

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        Sort sort = "id".equals(sortBy)
                ? Sort.by(sortDirection, "id")
                : Sort.by(sortDirection, sortBy).and(Sort.by(sortDirection, "id"));
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        String term = (filter.search() == null) ? "" : filter.search().trim();

        Page<ServiceRequestResponse> result = requestRepository.searchForAdmin(
                        filter.status(),
                        filter.priority(),
                        filter.category(),
                        filter.assignedToId(),
                        filter.customerId(),
                        filter.unassigned(),
                        filter.overdue(),
                        term,
                        LocalDateTime.now(),
                        FINISHED,
                        pageable)
                .map(ServiceRequestMapper::toResponse);

        return PageResponse.from(result);
    }
}