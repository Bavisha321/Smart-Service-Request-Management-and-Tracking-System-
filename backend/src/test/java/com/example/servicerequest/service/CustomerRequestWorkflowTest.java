package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.RequestHistory;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.repository.RequestHistoryRepository;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerRequestWorkflowTest {

    private static final String EMAIL = "asha@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceRequestRepository requestRepository;

    @Mock
    private RequestHistoryRepository historyRepository;

    @InjectMocks
    private CustomerRequestService service;

    private User customer() {
        return User.builder().id(1L).fullName("Asha Rao").email(EMAIL)
                .role(Role.CUSTOMER).active(true).build();
    }

    private ServiceRequest request(Status status) {
        return ServiceRequest.builder()
                .id(10L)
                .title("Leak")
                .description("Pipe is leaking")
                .category(Category.PLUMBING)
                .priority(Priority.HIGH)
                .status(status)
                .customer(customer())
                .resolutionNotes(status == Status.RESOLVED ? "Fixed the pipe" : null)
                .dueDate(LocalDateTime.now().plusDays(2))
                .build();
    }

    private void stubOwned(ServiceRequest request) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.findByIdAndCustomerId(10L, 1L)).thenReturn(Optional.of(request));
    }

    @Test
    void closeResolvedRequestWorks() {
        stubOwned(request(Status.RESOLVED));
        when(requestRepository.save(any(ServiceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceRequestResponse response = service.closeRequest(EMAIL, 10L);

        assertEquals(Status.CLOSED, response.status());
        ArgumentCaptor<RequestHistory> captor = ArgumentCaptor.forClass(RequestHistory.class);
        verify(historyRepository).save(captor.capture());
        assertEquals(Status.RESOLVED, captor.getValue().getOldStatus());
        assertEquals(Status.CLOSED, captor.getValue().getNewStatus());
        assertEquals("Closed by customer", captor.getValue().getNote());
    }

    @Test
    void closeRejectedFromPending() {
        stubOwned(request(Status.PENDING));

        assertThrows(BadRequestException.class, () -> service.closeRequest(EMAIL, 10L));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void reopenResolvedRequestClearsNotesAndWritesReason() {
        stubOwned(request(Status.RESOLVED));
        when(requestRepository.save(any(ServiceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceRequestResponse response = service.reopenRequest(EMAIL, 10L, " Still leaking ");

        assertEquals(Status.IN_PROGRESS, response.status());
        assertNull(response.resolutionNotes());
        ArgumentCaptor<RequestHistory> captor = ArgumentCaptor.forClass(RequestHistory.class);
        verify(historyRepository).save(captor.capture());
        assertEquals("Reopened by customer: Still leaking", captor.getValue().getNote());
    }

    @Test
    void reopenRejectedFromAssigned() {
        stubOwned(request(Status.ASSIGNED));

        assertThrows(BadRequestException.class,
                () -> service.reopenRequest(EMAIL, 10L, "Not working"));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void reopenRejectedFromClosed() {
        stubOwned(request(Status.CLOSED));

        assertThrows(BadRequestException.class,
                () -> service.reopenRequest(EMAIL, 10L, "Not working"));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
    }
}