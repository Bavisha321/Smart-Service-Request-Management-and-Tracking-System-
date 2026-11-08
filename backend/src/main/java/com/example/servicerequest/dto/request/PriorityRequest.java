package com.example.servicerequest.dto.request;

import com.example.servicerequest.enums.Priority;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PriorityRequest {

    @NotNull(message = "Priority is required")
    private Priority priority;
}