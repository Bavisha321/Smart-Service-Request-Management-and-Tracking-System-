package com.example.servicerequest.controller;

import com.example.servicerequest.dto.response.AdminDashboardResponse;
import com.example.servicerequest.dto.response.CustomerDashboardResponse;
import com.example.servicerequest.dto.response.WorkerDashboardResponse;
import com.example.servicerequest.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminDashboardResponse> adminDashboard() {
        return ResponseEntity.ok(dashboardService.adminDashboard());
    }

    @GetMapping("/customer/dashboard")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerDashboardResponse> customerDashboard(Authentication authentication) {
        return ResponseEntity.ok(dashboardService.customerDashboard(authentication.getName()));
    }

    @GetMapping("/worker/dashboard")
    @PreAuthorize("hasRole('WORKER')")
    public ResponseEntity<WorkerDashboardResponse> workerDashboard(Authentication authentication) {
        return ResponseEntity.ok(dashboardService.workerDashboard(authentication.getName()));
    }
}