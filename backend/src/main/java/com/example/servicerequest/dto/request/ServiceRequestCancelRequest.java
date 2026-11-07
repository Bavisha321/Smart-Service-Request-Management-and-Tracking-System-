package com.example.servicerequest.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequestCancelRequest {

    @Size(max = 500, message = "Reason must be at most 500 characters")
    private String reason;
}