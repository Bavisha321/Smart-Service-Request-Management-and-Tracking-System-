package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.AdminRequestFilter;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.dto.response.ServiceRequestResponse;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.repository.ServiceRequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminRequestQueryServiceTest {

    @Mock
    private ServiceRequestRepository requestRepository;

    @InjectMocks
    private AdminRequestQueryService service;

    private static final AdminRequestFilter NO_FILTER =
            new AdminRequestFilter(null, null, null, null, null, false, false, null);

    private void stubEmptyResult() {
        when(requestRepository.searchForAdmin(any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), anyString(), any(LocalDateTime.class),
                anyList(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));
    }

    private ServiceRequest request(Long id, Status status, LocalDateTime dueDate) {
        return ServiceRequest.builder()
                .id(id)
                .title("Leak")
                .description("Pipe is leaking")
                .category(Category.PLUMBING)
                .priority(Priority.HIGH)
                .status(status)
                .customer(User.builder().id(3L).fullName("Asha Rao")
                        .email("asha@example.com").role(Role.CUSTOMER).active(true).build())
                .dueDate(dueDate)
                .build();
    }

    @Test
    void passesFiltersAndFinishedStatusesToRepository() {
        stubEmptyResult();
        AdminRequestFilter filter = new AdminRequestFilter(
                Status.PENDING, Priority.HIGH, null, 5L, null, true, true, "  leak ");

        service.search(filter, "dueDate", "asc", 0, 10);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(requestRepository).searchForAdmin(
                eq(Status.PENDING), eq(Priority.HIGH), isNull(), eq(5L), isNull(),
                eq(true), eq(true), eq("leak"), any(LocalDateTime.class),
                eq(List.of(Status.RESOLVED, Status.CLOSED, Status.CANCELLED)),
                captor.capture());

        Sort.Order order = captor.getValue().getSort().getOrderFor("dueDate");
        assertNotNull(order);
        assertEquals(Sort.Direction.ASC, order.getDirection());
    }

    @Test
    void nullSearchBecomesEmptyString() {
        stubEmptyResult();

        service.search(NO_FILTER, "createdAt", "desc", 0, 10);

        verify(requestRepository).searchForAdmin(
                any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), eq(""), any(LocalDateTime.class),
                anyList(), any(Pageable.class));
    }

    @Test
    void capsPageSizeAndFixesNegativePage() {
        stubEmptyResult();

        service.search(NO_FILTER, "createdAt", "desc", -4, 500);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(requestRepository).searchForAdmin(
                any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), anyString(), any(LocalDateTime.class),
                anyList(), captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(50, captor.getValue().getPageSize());
    }

    @Test
    void rejectsSortFieldOutsideWhitelist() {
        assertThrows(BadRequestException.class,
                () -> service.search(NO_FILTER, "passwordHash", "asc", 0, 10));

        verify(requestRepository, never()).searchForAdmin(
                any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), anyString(), any(LocalDateTime.class),
                anyList(), any(Pageable.class));
    }

    @Test
    void rejectsUnknownDirection() {
        assertThrows(BadRequestException.class,
                () -> service.search(NO_FILTER, "createdAt", "sideways", 0, 10));
    }

    @Test
    void marksOverdueOnlyForUnfinishedRequestsPastDueDate() {
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        ServiceRequest overdue = request(1L, Status.PENDING, yesterday);
        ServiceRequest closedLate = request(2L, Status.CLOSED, yesterday);
        ServiceRequest onTime = request(3L, Status.PENDING, LocalDateTime.now().plusDays(2));

        when(requestRepository.searchForAdmin(any(), any(), any(), any(), any(),
                anyBoolean(), anyBoolean(), anyString(), any(LocalDateTime.class),
                anyList(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(overdue, closedLate, onTime)));

        PageResponse<ServiceRequestResponse> response =
                service.search(NO_FILTER, "createdAt", "desc", 0, 10);

        assertEquals(3, response.content().size());
        assertTrue(response.content().get(0).overdue());
        assertFalse(response.content().get(1).overdue());
        assertFalse(response.content().get(2).overdue());
    }
}