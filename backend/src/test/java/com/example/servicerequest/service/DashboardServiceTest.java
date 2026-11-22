package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.AdminDashboardResponse;
import com.example.servicerequest.dto.response.CustomerDashboardResponse;
import com.example.servicerequest.dto.response.WorkerDashboardResponse;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.repository.FeedbackRepository;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceRequestRepository requestRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @InjectMocks
    private DashboardService service;

    private static List<Object[]> rows(Object[]... rows) {
        return Arrays.asList(rows);
    }

    @Test
    void adminDashboardFillsMissingValuesWithZeroAndRoundsAverage() {
        when(requestRepository.countByStatusGrouped())
                .thenReturn(rows(new Object[]{Status.PENDING, 3L}, new Object[]{Status.RESOLVED, 1L}));
        when(requestRepository.countByPriorityGrouped())
                .thenReturn(rows(new Object[]{Priority.HIGH, 4L}));
        when(requestRepository.countByCategoryGrouped())
                .thenReturn(rows(new Object[]{Category.PLUMBING, 4L}));
        when(requestRepository.countOverdue(any(LocalDateTime.class), anyList())).thenReturn(2L);
        when(userRepository.countByRoleGrouped())
                .thenReturn(rows(new Object[]{Role.CUSTOMER, 2L}, new Object[]{Role.ADMIN, 1L}));
        when(userRepository.countByActive(false)).thenReturn(1L);
        when(feedbackRepository.count()).thenReturn(3L);
        when(feedbackRepository.averageRating()).thenReturn(4.3333);

        AdminDashboardResponse response = service.adminDashboard();

        assertEquals(4, response.totalRequests());
        assertEquals(3, response.awaitingAssignment());
        assertEquals(2, response.overdueRequests());
        assertEquals(3L, response.requestsByStatus().get("PENDING"));
        assertEquals(0L, response.requestsByStatus().get("ASSIGNED"));
        assertEquals(4L, response.requestsByPriority().get("HIGH"));
        assertEquals(0L, response.requestsByPriority().get("LOW"));
        assertEquals(4L, response.requestsByCategory().get("PLUMBING"));
        assertEquals(2L, response.usersByRole().get("CUSTOMER"));
        assertEquals(0L, response.usersByRole().get("WORKER"));
        assertEquals(1, response.inactiveUsers());
        assertEquals(3, response.feedbackCount());
        assertEquals(4.33, response.averageRating(), 0.001);
    }

    @Test
    void adminDashboardAverageRatingIsNullWithoutFeedback() {
        when(feedbackRepository.averageRating()).thenReturn(null);

        AdminDashboardResponse response = service.adminDashboard();

        assertNull(response.averageRating());
        assertEquals(0, response.totalRequests());
        assertEquals(0L, response.requestsByStatus().get("PENDING"));
    }

    @Test
    void customerDashboardCountsOpenAndOverdueRequests() {
        User customer = User.builder().id(1L).fullName("Asha Rao").email("asha@example.com")
                .role(Role.CUSTOMER).active(true).build();
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(customer));
        when(requestRepository.countByStatusForCustomer(1L)).thenReturn(rows(
                new Object[]{Status.PENDING, 2L},
                new Object[]{Status.IN_PROGRESS, 1L},
                new Object[]{Status.RESOLVED, 1L},
                new Object[]{Status.CANCELLED, 1L}));
        when(requestRepository.countOverdueForCustomer(eq(1L), any(LocalDateTime.class), anyList()))
                .thenReturn(1L);

        CustomerDashboardResponse response = service.customerDashboard("asha@example.com");

        assertEquals(5, response.totalRequests());
        assertEquals(3, response.openRequests());
        assertEquals(1, response.overdueRequests());
        assertEquals(1L, response.requestsByStatus().get("RESOLVED"));
    }

    @Test
    void workerDashboardSplitsActiveAndCompleted() {
        User worker = User.builder().id(5L).fullName("Ravi Kumar").email("ravi@example.com")
                .role(Role.WORKER).active(true).build();
        when(userRepository.findByEmail("ravi@example.com")).thenReturn(Optional.of(worker));
        when(requestRepository.countByStatusForWorker(5L)).thenReturn(rows(
                new Object[]{Status.ASSIGNED, 1L},
                new Object[]{Status.IN_PROGRESS, 2L},
                new Object[]{Status.ON_HOLD, 1L},
                new Object[]{Status.RESOLVED, 3L},
                new Object[]{Status.CLOSED, 1L}));
        when(requestRepository.countOverdueForWorker(eq(5L), any(LocalDateTime.class), anyList()))
                .thenReturn(2L);

        WorkerDashboardResponse response = service.workerDashboard("ravi@example.com");

        assertEquals(8, response.totalAssigned());
        assertEquals(4, response.activeRequests());
        assertEquals(4, response.completedRequests());
        assertEquals(2, response.overdueRequests());
    }
}