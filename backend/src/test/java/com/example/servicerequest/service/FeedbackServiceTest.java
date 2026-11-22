package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.FeedbackCreateRequest;
import com.example.servicerequest.dto.response.FeedbackResponse;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.entity.Feedback;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Category;
import com.example.servicerequest.enums.Priority;
import com.example.servicerequest.enums.Role;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.DuplicateResourceException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.repository.FeedbackRepository;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    private static final String EMAIL = "asha@example.com";

    @Mock
    private UserRepository userRepository;

    @Mock
    private ServiceRequestRepository requestRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @InjectMocks
    private FeedbackService service;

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
                .build();
    }

    private void stubOwned(ServiceRequest request) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.findByIdAndCustomerId(10L, 1L)).thenReturn(Optional.of(request));
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"RESOLVED", "CLOSED"})
    void submitCreatesFeedbackForResolvedOrClosedRequest(Status status) {
        stubOwned(request(status));
        when(feedbackRepository.existsByRequestId(10L)).thenReturn(false);
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(invocation -> {
            Feedback saved = invocation.getArgument(0);
            saved.setId(7L);
            return saved;
        });

        FeedbackResponse response =
                service.submit(EMAIL, 10L, new FeedbackCreateRequest(5, " Great service "));

        assertEquals(7L, response.id());
        assertEquals(10L, response.requestId());
        assertEquals("Leak", response.requestTitle());
        assertEquals("Asha Rao", response.customerName());
        assertEquals(5, response.rating());
        assertEquals("Great service", response.comments());
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"RESOLVED", "CLOSED"}, mode = EnumSource.Mode.EXCLUDE)
    void submitRejectedForOtherStatuses(Status status) {
        stubOwned(request(status));

        assertThrows(BadRequestException.class,
                () -> service.submit(EMAIL, 10L, new FeedbackCreateRequest(4, "ok")));

        verifyNoInteractions(feedbackRepository);
    }

    @Test
    void submitRejectsDuplicateFeedback() {
        stubOwned(request(Status.RESOLVED));
        when(feedbackRepository.existsByRequestId(10L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> service.submit(EMAIL, 10L, new FeedbackCreateRequest(4, "ok")));

        verify(feedbackRepository, never()).save(any(Feedback.class));
    }

    @Test
    void submitStoresBlankCommentsAsNull() {
        stubOwned(request(Status.CLOSED));
        when(feedbackRepository.existsByRequestId(10L)).thenReturn(false);
        when(feedbackRepository.save(any(Feedback.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.submit(EMAIL, 10L, new FeedbackCreateRequest(4, "   "));

        ArgumentCaptor<Feedback> captor = ArgumentCaptor.forClass(Feedback.class);
        verify(feedbackRepository).save(captor.capture());
        assertNull(captor.getValue().getComments());
        assertEquals(4, captor.getValue().getRating());
    }

    @Test
    void submitForRequestOfAnotherCustomerIsNotFound() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(customer()));
        when(requestRepository.findByIdAndCustomerId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.submit(EMAIL, 99L, new FeedbackCreateRequest(5, "ok")));

        verifyNoInteractions(feedbackRepository);
    }

    @Test
    void getReturnsFeedbackOfOwnRequest() {
        ServiceRequest request = request(Status.CLOSED);
        stubOwned(request);
        Feedback feedback = Feedback.builder().id(7L).request(request).customer(customer())
                .rating(4).comments("Good").build();
        when(feedbackRepository.findByRequestId(10L)).thenReturn(Optional.of(feedback));

        FeedbackResponse response = service.get(EMAIL, 10L);

        assertEquals(7L, response.id());
        assertEquals(4, response.rating());
        assertEquals("Good", response.comments());
    }

    @Test
    void getThrowsWhenNoFeedbackYet() {
        stubOwned(request(Status.RESOLVED));
        when(feedbackRepository.findByRequestId(10L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.get(EMAIL, 10L));
    }

    @Test
    void listAllCapsPageSizeAndFixesNegativePage() {
        when(feedbackRepository.findAllWithDetails(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        PageResponse<FeedbackResponse> response = service.listAll(-3, 500);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(feedbackRepository).findAllWithDetails(captor.capture());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(50, captor.getValue().getPageSize());
        assertEquals(0, response.content().size());
    }
}