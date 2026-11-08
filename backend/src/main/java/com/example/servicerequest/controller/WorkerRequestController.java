package com.example.servicerequest.controller;

import com.example.servicerequest.dto.request.NoteRequest;
import com.example.servicerequest.dto.request.ReasonRequest;
import com.example.servicerequest.dto.request.ResolveRequest;
import com.example.servicerequest.dto.request.WorkerStatusRequest;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.service.WorkerRequestService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/worker/requests")
@PreAuthorize("hasRole('WORKER')")
@RequiredArgsConstructor
public class WorkerRequestController {

    private final WorkerRequestService workerRequestService;

    @GetMapping
    public ResponseEntity<PageResponse<ServiceRequestResponse>> listAssigned(
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ResponseEntity.ok(
                workerRequestService.listAssigned(authentication.getName(), status, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRequestDetailResponse> getRequest(
            @PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(workerRequestService.getRequest(authentication.getName(), id));
    }

    @PostMapping("/{id}/accept")
    public ResponseEntity<ServiceRequestResponse> accept(
            @PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(workerRequestService.accept(authentication.getName(), id));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ServiceRequestResponse> reject(
            @PathVariable Long id,
            @Valid @RequestBody ReasonRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(
                workerRequestService.reject(authentication.getName(), id, body.getReason()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ServiceRequestResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody WorkerStatusRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(workerRequestService.updateStatus(
                authentication.getName(), id, body.getStatus(), body.getNote()));
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<ServiceRequestResponse> addNote(
            @PathVariable Long id,
            @Valid @RequestBody NoteRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(
                workerRequestService.addNote(authentication.getName(), id, body.getNote()));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<ServiceRequestResponse> resolve(
            @PathVariable Long id,
            @Valid @RequestBody ResolveRequest body,
            Authentication authentication) {
        return ResponseEntity.ok(workerRequestService.resolve(
                authentication.getName(), id, body.getResolutionNotes()));
    }
}