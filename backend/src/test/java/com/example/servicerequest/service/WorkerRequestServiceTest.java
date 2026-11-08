package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.PageResponse;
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
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkerRequestServiceTest {

    private static final String EMAIL = "ravi@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceRequestRepository requestRepository;

    @Mock
    private RequestHistoryService historyService;

    @InjectMocks
    private WorkerRequestService service;

    private User worker() {
        return User.builder().id(5L).fullName("Ravi Kumar").email(EMAIL)
                .role(Role.WORKER).active(true).build();
    }

    private ServiceRequest assignedRequest(Status status) {
        return ServiceRequest.builder()
                .id(10L)
                .title("Leak")
                .description("Pipe is leaking")
                .category(Category.PLUMBING)
                .priority(Priority.HIGH)
                .status(status)
                .customer(User.builder().id(3L).fullName("Asha Rao")
                        .email("asha@example.com").role(Role.CUSTOMER).active(true).build())
                .assignedTo(worker())
                .createdAt(LocalDateTime.now().minusHours(1))
                .dueDate(LocalDateTime.now().plusDays(2))
                .build();
    }

    private void stubWorkerAndRequest(ServiceRequest request) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(worker()));
        when(requestRepository.findByIdAndAssignedToId(10L, 5L)).thenReturn(Optional.of(request));
    }

    private void stubSave() {
        when(requestRepository.save(any(ServiceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void acceptMovesAssignedToInProgress() {
        stubWorkerAndRequest(assignedRequest(Status.ASSIGNED));
        stubSave();

        ServiceRequestResponse response = service.accept(EMAIL, 10L);

        assertEquals(Status.IN_PROGRESS, response.status());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.ASSIGNED), eq(Status.IN_PROGRESS), eq("Accepted by Ravi Kumar"));
    }

    @Test
    void acceptRejectedWhenNotAssigned() {
        stubWorkerAndRequest(assignedRequest(Status.IN_PROGRESS));

        assertThrows(BadRequestException.class, () -> service.accept(EMAIL, 10L));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void rejectClearsAssignmentAndReturnsToPending() {
        stubWorkerAndRequest(assignedRequest(Status.ASSIGNED));
        stubSave();

        ServiceRequestResponse response = service.reject(EMAIL, 10L, " Not my skill ");

        assertEquals(Status.PENDING, response.status());
        assertNull(response.assignedToId());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.ASSIGNED), eq(Status.PENDING), eq("Rejected by Ravi Kumar: Not my skill"));
    }

    @Test
    void holdRequiresReason() {
        stubWorkerAndRequest(assignedRequest(Status.IN_PROGRESS));

        assertThrows(BadRequestException.class,
                () -> service.updateStatus(EMAIL, 10L, Status.ON_HOLD, "  "));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void holdFromInProgressWorks() {
        stubWorkerAndRequest(assignedRequest(Status.IN_PROGRESS));
        stubSave();

        ServiceRequestResponse response =
                service.updateStatus(EMAIL, 10L, Status.ON_HOLD, "Waiting for spare part");

        assertEquals(Status.ON_HOLD, response.status());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.IN_PROGRESS), eq(Status.ON_HOLD), eq("Put on hold: Waiting for spare part"));
    }

    @Test
    void resumeFromHoldWorks() {
        stubWorkerAndRequest(assignedRequest(Status.ON_HOLD));
        stubSave();

        ServiceRequestResponse response = service.updateStatus(EMAIL, 10L, Status.IN_PROGRESS, null);

        assertEquals(Status.IN_PROGRESS, response.status());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.ON_HOLD), eq(Status.IN_PROGRESS), eq("Resumed work"));
    }

    @Test
    void updateStatusRejectsOtherTargets() {
        stubWorkerAndRequest(assignedRequest(Status.IN_PROGRESS));

        assertThrows(BadRequestException.class,
                () -> service.updateStatus(EMAIL, 10L, Status.CLOSED, "done"));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void assignedRequestMustBeAcceptedNotUpdated() {
        stubWorkerAndRequest(assignedRequest(Status.ASSIGNED));

        assertThrows(BadRequestException.class,
                () -> service.updateStatus(EMAIL, 10L, Status.IN_PROGRESS, null));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void resolveFromInProgressStoresNotes() {
        stubWorkerAndRequest(assignedRequest(Status.IN_PROGRESS));
        stubSave();

        ServiceRequestResponse response = service.resolve(EMAIL, 10L, " Replaced the joint ");

        assertEquals(Status.RESOLVED, response.status());
        assertEquals("Replaced the joint", response.resolutionNotes());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.IN_PROGRESS), eq(Status.RESOLVED), eq("Resolved: Replaced the joint"));
    }

    @Test
    void resolveRejectedFromOnHold() {
        stubWorkerAndRequest(assignedRequest(Status.ON_HOLD));

        assertThrows(BadRequestException.class, () -> service.resolve(EMAIL, 10L, "Fixed"));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void addNoteWritesHistoryWithSameStatus() {
        stubWorkerAndRequest(assignedRequest(Status.ON_HOLD));

        ServiceRequestResponse response = service.addNote(EMAIL, 10L, " Waiting for part ");

        assertEquals(Status.ON_HOLD, response.status());
        verify(historyService).record(any(ServiceRequest.class), any(User.class),
                eq(Status.ON_HOLD), eq(Status.ON_HOLD), eq("Progress note: Waiting for part"));
    }

    @Test
    void requestNotAssignedToWorkerIsNotFound() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(worker()));
        when(requestRepository.findByIdAndAssignedToId(99L, 5L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.accept(EMAIL, 99L));
    }

    @Test
    void listCapsPageSizeAndFixesNegativePage() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(worker()));
        when(requestRepository.searchForWorker(eq(5L), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<ServiceRequestResponse> response = service.listAssigned(EMAIL, null, -2, 500);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(requestRepository).searchForWorker(eq(5L), any(), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(50, captor.getValue().getPageSize());
        assertEquals(0, response.content().size());
    }
}