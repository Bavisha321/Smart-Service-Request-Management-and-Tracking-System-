package com.example.servicerequest.controller;

import com.example.servicerequest.dto.request.AssignRequest;
import com.example.servicerequest.dto.request.PriorityRequest;
import com.example.servicerequest.dto.request.ReasonRequest;
import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.service.AdminRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/requests")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminRequestController {

    private final AdminRequestService adminRequestService;

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRequestDetailResponse> getRequest(@PathVariable Long id) {
        return ResponseEntity.ok(adminRequestService.getRequest(id));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<ServiceRequestResponse> assign(
            @PathVariable Long id,
            @Valid @RequestBody AssignRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(
                adminRequestService.assign(authentication.getName(), id, body.getWorkerId()));
    }

    @PatchMapping("/{id}/priority")
    public ResponseEntity<ServiceRequestResponse> changePriority(
            @PathVariable Long id,
            @Valid @RequestBody PriorityRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(
                adminRequestService.changePriority(authentication.getName(), id, body.getPriority()));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ServiceRequestResponse> cancel(
            @PathVariable Long id,
            @Valid @RequestBody ReasonRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(
                adminRequestService.cancel(authentication.getName(), id, body.getReason()));
    }
}