package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.ServiceRequestCreateRequest;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.RequestHistory;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.repository.RequestHistoryRepository;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerRequestServiceTest {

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

    private ServiceRequest requestWithStatus(Status status) {
        return ServiceRequest.builder()
                .id(10L)
                .title("Leak")
                .description("Pipe is leaking")
                .category(Category.PLUMBING)
                .priority(Priority.HIGH)
                .status(status)
                .customer(customer())
                .dueDate(LocalDateTime.now().plusDays(2))
                .build();
    }

    private void stubSave() {
        when(requestRepository.save(any(ServiceRequest.class))).thenAnswer(invocation -> {
            ServiceRequest saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });
    }

    @ParameterizedTest
    @CsvSource({"CRITICAL,1", "HIGH,2", "MEDIUM,5", "LOW,7"})
    void createRequestCalculatesDueDateFromPriority(Priority priority, int days) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        stubSave();

        LocalDateTime before = LocalDateTime.now();
        service.createRequest(EMAIL,
                new ServiceRequestCreateRequest("Leak", "Pipe is leaking", Category.PLUMBING, priority));
        LocalDateTime after = LocalDateTime.now();

        ArgumentCaptor<ServiceRequest> captor = ArgumentCaptor.forClass(ServiceRequest.class);
        verify(requestRepository).save(captor.capture());
        LocalDateTime due = captor.getValue().getDueDate();

        assertFalse(due.isBefore(before.plusDays(days)));
        assertFalse(due.isAfter(after.plusDays(days)));
    }

    @Test
    void createRequestStartsPendingAndWritesHistory() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        stubSave();

        ServiceRequestResponse response = service.createRequest(EMAIL,
                new ServiceRequestCreateRequest("  Leak  ", "Pipe is leaking", Category.PLUMBING, Priority.HIGH));

        assertEquals(10L, response.id());
        assertEquals("Leak", response.title());
        assertEquals(Status.PENDING, response.status());
        assertNull(response.assignedToName());
        assertFalse(response.overdue());

        ArgumentCaptor<RequestHistory> captor = ArgumentCaptor.forClass(RequestHistory.class);
        verify(historyRepository).save(captor.capture());
        assertNull(captor.getValue().getOldStatus());
        assertEquals(Status.PENDING, captor.getValue().getNewStatus());
        assertEquals(EMAIL, captor.getValue().getChangedBy().getEmail());
    }

    @Test
    void getRequestReturnsDetailWithHistory() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.findByIdAndCustomerId(10L, 1L))
                .thenReturn(Optional.of(requestWithStatus(Status.PENDING)));
        RequestHistory entry = RequestHistory.builder()
                .id(1L).newStatus(Status.PENDING).changedBy(customer()).note("Request created").build();
        when(historyRepository.findByRequestIdOrderByCreatedAtAscIdAsc(10L)).thenReturn(List.of(entry));

        ServiceRequestDetailResponse detail = service.getRequest(EMAIL, 10L);

        assertEquals(10L, detail.request().id());
        assertEquals(1, detail.history().size());
        assertEquals("Request created", detail.history().get(0).note());
        assertEquals("Asha Rao", detail.history().get(0).changedByName());
    }

    @Test
    void getRequestOfAnotherCustomerIsNotFound() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.findByIdAndCustomerId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getRequest(EMAIL, 99L));
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"PENDING", "ASSIGNED"})
    void cancelIsAllowedFromPendingAndAssigned(Status status) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.findByIdAndCustomerId(10L, 1L))
                .thenReturn(Optional.of(requestWithStatus(status)));
        when(requestRepository.save(any(ServiceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ServiceRequestResponse response = service.cancelRequest(EMAIL, 10L, "Not needed");

        assertEquals(Status.CANCELLED, response.status());

        ArgumentCaptor<RequestHistory> captor = ArgumentCaptor.forClass(RequestHistory.class);
        verify(historyRepository).save(captor.capture());
        assertEquals(status, captor.getValue().getOldStatus());
        assertEquals(Status.CANCELLED, captor.getValue().getNewStatus());
        assertEquals("Cancelled by customer: Not needed", captor.getValue().getNote());
    }

    @ParameterizedTest
    @EnumSource(value = Status.class,
            names = {"IN_PROGRESS", "ON_HOLD", "RESOLVED", "CLOSED", "CANCELLED"})
    void cancelIsRejectedFromOtherStatuses(Status status) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.findByIdAndCustomerId(10L, 1L))
                .thenReturn(Optional.of(requestWithStatus(status)));

        assertThrows(BadRequestException.class, () -> service.cancelRequest(EMAIL, 10L, null));

        verify(requestRepository, never()).save(any(ServiceRequest.class));
        verify(historyRepository, never()).save(any(RequestHistory.class));
    }

    @Test
    void listCapsPageSizeAndFixesNegativePage() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.searchForCustomer(eq(1L), any(), any(), any(), anyString(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<ServiceRequestResponse> response =
                service.listMyRequests(EMAIL, null, null, null, null, -3, 500);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(requestRepository).searchForCustomer(eq(1L), any(), any(), any(), anyString(), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(50, captor.getValue().getPageSize());
        assertEquals(0, response.content().size());
    }
}