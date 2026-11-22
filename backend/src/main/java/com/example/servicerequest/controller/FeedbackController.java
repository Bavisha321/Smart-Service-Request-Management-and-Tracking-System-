package com.example.servicerequest.controller;

import com.example.servicerequest.dto.request.FeedbackCreateRequest;
import com.example.servicerequest.dto.response.FeedbackResponse;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.service.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @PostMapping("/customer/requests/{id}/feedback")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<FeedbackResponse> submit(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackCreateRequest body,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.submit(authentication.getName(), id, body));
    }

    @GetMapping("/customer/requests/{id}/feedback")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<FeedbackResponse> get(
            @PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(feedbackService.get(authentication.getName(), id));
    }

    @GetMapping("/admin/feedback")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<FeedbackResponse>> listAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(feedbackService.listAll(page, size));
    }
}