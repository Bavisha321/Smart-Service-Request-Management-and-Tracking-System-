package com.example.servicerequest.dto.response;

import java.util.List;

public record ServiceRequestDetailResponse(
        ServiceRequestResponse request,
        List<RequestHistoryResponse> history
) {
}