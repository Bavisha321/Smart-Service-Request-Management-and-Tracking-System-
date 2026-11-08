package com.example.servicerequest.controller;

import com.example.servicerequest.dto.request.ReasonRequest;
import com.example.servicerequest.dto.request.ServiceRequestCancelRequest;
import com.example.servicerequest.dto.request.ServiceRequestCreateRequest;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.service.CustomerRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/requests")
@PreAuthorize("hasRole('CUSTOMER')")
@RequiredArgsConstructor
public class CustomerRequestController {

    private final CustomerRequestService requestService;

    @PostMapping
    public ResponseEntity<ServiceRequestResponse> createRequest(
            @Valid @RequestBody ServiceRequestCreateRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(requestService.createRequest(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ServiceRequestResponse>> listMyRequests(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ResponseEntity.ok(requestService.listMyRequests(
                authentication.getName(), status, category, priority, search, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRequestDetailResponse> getRequest(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(requestService.getRequest(authentication.getName(), id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ServiceRequestResponse> cancelRequest(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) ServiceRequestCancelRequest body,
            Authentication authentication) {
        String reason = (body == null) ? null : body.getReason();
        return ResponseEntity.ok(requestService.cancelRequest(authentication.getName(), id, reason));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<ServiceRequestResponse> closeRequest(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(requestService.closeRequest(authentication.getName(), id));
    }

    @PostMapping("/{id}/reopen")
    public ResponseEntity<ServiceRequestResponse> reopenRequest(
            @PathVariable Long id,
            @Valid @RequestBody ReasonRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(
                requestService.reopenRequest(authentication.getName(), id, body.getReason()));
    }
}