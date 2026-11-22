package com.example.servicerequest.service;

import com.example.servicerequest.dto.request.FeedbackCreateRequest;
import com.example.servicerequest.dto.response.FeedbackResponse;
import com.example.servicerequest.dto.response.PageResponse;
import com.example.servicerequest.entity.Feedback;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.exception.BadRequestException;
import com.example.servicerequest.exception.DuplicateResourceException;
import com.example.servicerequest.exception.ResourceNotFoundException;
import com.example.servicerequest.repository.FeedbackRepository;
import com.example.servicerequest.repository.ServiceRequestRepository;
import com.example.servicerequest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Set<Status> FEEDBACK_ALLOWED = EnumSet.of(Status.RESOLVED, Status.CLOSED);

    private final UserRepository userRepository;
    private final ServiceRequestRepository requestRepository;
    private final FeedbackRepository feedbackRepository;

    @Transactional
    public FeedbackResponse submit(String email, Long requestId, FeedbackCreateRequest dto) {
        User customer = getUser(email);
        ServiceRequest request = findOwnedRequest(customer, requestId);

        if (!FEEDBACK_ALLOWED.contains(request.getStatus())) {
            throw new BadRequestException(
                    "Feedback can only be submitted for resolved or closed requests. Current status: "
                            + request.getStatus());
        }
        if (feedbackRepository.existsByRequestId(requestId)) {
            throw new DuplicateResourceException("Feedback has already been submitted for this request");
        }

        String comments = (dto.getComments() == null || dto.getComments().isBlank())
                ? null
                : dto.getComments().trim();

        Feedback saved = feedbackRepository.save(Feedback.builder()
                .request(request)
                .customer(customer)
                .rating(dto.getRating())
                .comments(comments)
                .build());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FeedbackResponse get(String email, Long requestId) {
        User customer = getUser(email);
        findOwnedRequest(customer, requestId);

        Feedback feedback = feedbackRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found for this request"));
        return toResponse(feedback);
    }

    @Transactional(readOnly = true)
    public PageResponse<FeedbackResponse> listAll(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

        Page<FeedbackResponse> result = feedbackRepository.findAllWithDetails(pageable)
                .map(this::toResponse);
        return PageResponse.from(result);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ServiceRequest findOwnedRequest(User customer, Long requestId) {
        return requestRepository.findByIdAndCustomerId(requestId, customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Service request not found"));
    }

    private FeedbackResponse toResponse(Feedback feedback) {
        return new FeedbackResponse(
                feedback.getId(),
                feedback.getRequest().getId(),
                feedback.getRequest().getTitle(),
                feedback.getCustomer().getId(),
                feedback.getCustomer().getFullName(),
                feedback.getRating(),
                feedback.getComments(),
                feedback.getCreatedAt()
        );
    }
}