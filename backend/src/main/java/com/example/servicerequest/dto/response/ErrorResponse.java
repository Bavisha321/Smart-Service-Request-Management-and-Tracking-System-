

package com.example.servicerequest.dto.response;

import java.util.Map;

public record ErrorResponse(
        String timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors
) {
}