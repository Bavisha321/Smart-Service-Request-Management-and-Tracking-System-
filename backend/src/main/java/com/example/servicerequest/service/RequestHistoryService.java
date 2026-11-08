package com.example.servicerequest.service;

import com.example.servicerequest.dto.response.RequestHistoryResponse;
import com.example.servicerequest.dto.response.ServiceRequestDetailResponse;
import com.example.servicerequest.entity.RequestHistory;
import com.example.servicerequest.entity.ServiceRequest;
import com.example.servicerequest.entity.User;
import com.example.servicerequest.enums.Status;
import com.example.servicerequest.mapper.ServiceRequestMapper;
import com.example.servicerequest.repository.RequestHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestHistoryService {

    private static final int MAX_NOTE_LENGTH = 1000;

    private final RequestHistoryRepository historyRepository;

    public void record(ServiceRequest request, User changedBy,
                       Status oldStatus, Status newStatus, String note) {
        String safeNote = (note != null && note.length() > MAX_NOTE_LENGTH)
                ? note.substring(0, MAX_NOTE_LENGTH)
                : note;

        historyRepository.save(RequestHistory.builder()
                .request(request)
                .changedBy(changedBy)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .note(safeNote)
                .build());
    }

    public ServiceRequestDetailResponse detail(ServiceRequest request) {
        List<RequestHistoryResponse> history = historyRepository
                .findByRequestIdOrderByCreatedAtAscIdAsc(request.getId())
                .stream()
                .map(ServiceRequestMapper::toHistoryResponse)
                .toList();
        return new ServiceRequestDetailResponse(ServiceRequestMapper.toResponse(request), history);
    }
}