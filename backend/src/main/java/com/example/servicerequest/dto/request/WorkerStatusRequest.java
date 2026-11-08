package com.example.servicerequest.dto.request;

import com.example.servicerequest.enums.Status;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WorkerStatusRequest {

    @NotNull(message = "Status is required")
    private Status status;

    @Size(max = 500, message = "Note must be at most 500 characters")
    private String note;
}