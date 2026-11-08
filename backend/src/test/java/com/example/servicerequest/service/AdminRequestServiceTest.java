package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminRequestServiceTest {

    private static final String ADMIN_EMAIL = "admin@example.com";
    private static final LocalDateTime CREATED = LocalDateTime.of(2026, 11, 1, 10, 0);

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceRequestRepository requestRepository;

    @Mock
    private RequestHistoryService historyService;

    @InjectMocks
    private AdminRequestService service;

    private User admin() {
        return User.builder().id(1L).fullName("Admin").email(ADMIN_EMAIL)
                .role(Role.ADMIN).active(true).build();
    }

    private User user(Long id, String name, Role role, boolean active) {
        return User.builder().id(id).fullName(name)
                .email(name.toLowerCase().replace(' ', '.') + "@example.com")
                .role(role).active(active).build();
    }

    private ServiceRequest request(Status status, User assignedTo, Priority priority) {
        return ServiceRequest.builder()
                .id(10L)
                .title("Leak")
                .description("Pipe is leaking")
                .category(Category.PLUMBING)
                .priority(priority)
                .status(status)
                .customer(user(3L, "Asha Rao", Role.CUSTOMER, true))
                .assignedTo(assignedTo)
                .createdAt(CREATED)
                .dueDate(CREATED.plusDays(2))
                .build();
    }

    private void stubAdminAndRequest(ServiceRequest request) {
        when(userRepository.findByEmail(ADMIN_EMAIL)).thenReturn(Optional.of(admin()));
        when(requestRepository.findWithPartiesById(10L)).thenReturn(Optional.of(request));
    }

    private void stubSave() {
        when(requestRepository.save(any(ServiceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void assignPendingRequestSetsWorkerAndStatus() {
        stubAdminAndRequest(request(Status.PENDING, null, Priority.HIGH));
        when(userRepository.findById(5L))
                .thenReturn(Optional.of(user(5L, "Ravi Kumar", Role.WORKER, true)));
        stubSave();

        ServiceRequestResponse response = service.assign(ADMIN_EMAIL, 10L, 5L);

        assertEquals(Status.ASSIGNED, response.status());
        assertEquals(5L, response.assignedToId());
        assertEquals("Ravi Kumar", response.assignedToName());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.PENDING), eq(Status.ASSIGNED), eq("Assigned to Ravi Kumar"));
    }

    @Test
    void reassignKeepsAssignedStatusAndNotesPreviousWorker() {
        User previous = user(6L, "Meena Das", Role.WORKER, true);
        stubAdminAndRequest(request(Status.ASSIGNED, previous, Priority.HIGH));
        when(userRepository.findById(5L))
                .thenReturn(Optional.of(user(5L, "Ravi Kumar", Role.WORKER, true)));
        stubSave();

        ServiceRequestResponse response = service.assign(ADMIN_EMAIL, 10L, 5L);

        assertEquals(Status.ASSIGNED, response.status());
        assertEquals("Ravi Kumar", response.assignedToName());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.ASSIGNED), eq(Status.ASSIGNED),
                eq("Reassigned from Meena Das to Ravi Kumar"));
    }

    @Test
    void assignRejectsNonWorker() {
        stubAdminAndRequest(request(Status.PENDING, null, Priority.HIGH));
        when(userRepository.findById(5L))
                .thenReturn(Optional.of(user(5L, "Some Customer", Role.CUSTOMER, true)));

        assertThrows(BadRequestException.class, () -> service.assign(ADMIN_EMAIL, 10L, 5L));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void assignRejectsDeactivatedWorker() {
        stubAdminAndRequest(request(Status.PENDING, null, Priority.HIGH));
        when(userRepository.findById(5L))
                .thenReturn(Optional.of(user(5L, "Ravi Kumar", Role.WORKER, false)));

        assertThrows(BadRequestException.class, () -> service.assign(ADMIN_EMAIL, 10L, 5L));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void assignRejectsUnknownWorker() {
        stubAdminAndRequest(request(Status.PENDING, null, Priority.HIGH));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.assign(ADMIN_EMAIL, 10L, 99L));
    }

    @Test
    void assignRejectsWrongStatus() {
        stubAdminAndRequest(request(Status.IN_PROGRESS, null, Priority.HIGH));

        assertThrows(BadRequestException.class, () -> service.assign(ADMIN_EMAIL, 10L, 5L));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void assignRejectsSameWorker() {
        User ravi = user(5L, "Ravi Kumar", Role.WORKER, true);
        stubAdminAndRequest(request(Status.ASSIGNED, ravi, Priority.HIGH));
        when(userRepository.findById(5L)).thenReturn(Optional.of(ravi));

        assertThrows(BadRequestException.class, () -> service.assign(ADMIN_EMAIL, 10L, 5L));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void changePriorityRecalculatesDueDate() {
        stubAdminAndRequest(request(Status.PENDING, null, Priority.HIGH));
        stubSave();

        ServiceRequestResponse response = service.changePriority(ADMIN_EMAIL, 10L, Priority.CRITICAL);

        assertEquals(Priority.CRITICAL, response.priority());
        assertEquals(CREATED.plusDays(1), response.dueDate());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.PENDING), eq(Status.PENDING),
                eq("Priority changed from HIGH to CRITICAL"));
    }

    @Test
    void changePriorityRejectedForFinishedRequest() {
        stubAdminAndRequest(request(Status.RESOLVED, null, Priority.HIGH));

        assertThrows(BadRequestException.class,
                () -> service.changePriority(ADMIN_EMAIL, 10L, Priority.LOW));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void changePriorityRejectedWhenUnchanged() {
        stubAdminAndRequest(request(Status.PENDING, null, Priority.HIGH));

        assertThrows(BadRequestException.class,
                () -> service.changePriority(ADMIN_EMAIL, 10L, Priority.HIGH));
    }

    @Test
    void cancelAssignedRequestWritesHistory() {
        User ravi = user(5L, "Ravi Kumar", Role.WORKER, true);
        stubAdminAndRequest(request(Status.ASSIGNED, ravi, Priority.HIGH));
        stubSave();

        ServiceRequestResponse response = service.cancel(ADMIN_EMAIL, 10L, " Duplicate request ");

        assertEquals(Status.CANCELLED, response.status());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.ASSIGNED), eq(Status.CANCELLED),
                eq("Cancelled by admin: Duplicate request"));
    }

    @Test
    void cancelRejectedWhenInProgress() {
        stubAdminAndRequest(request(Status.IN_PROGRESS, null, Priority.HIGH));

        assertThrows(BadRequestException.class,
                () -> service.cancel(ADMIN_EMAIL, 10L, "Changed my mind"));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }
}