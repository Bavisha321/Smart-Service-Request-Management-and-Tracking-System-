package com.example.servicerequest.controller;

import com.example.servicerequest.dto.request.AdminRequestFilter;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.service.AdminRequestQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/requests")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminRequestQueryController {

    private final AdminRequestQueryService queryService;

    @GetMapping
    public ResponseEntity<PageResponse<ServiceRequestResponse>> search(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(defaultValue = "false") boolean unassigned,
            @RequestParam(defaultValue = "false") boolean overdue,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        AdminRequestFilter filter = new AdminRequestFilter(
                status, priority, category, assignedToId, customerId, unassigned, overdue, search);
        return ResponseEntity.ok(queryService.search(filter, sortBy, direction, page, size));
    }
}