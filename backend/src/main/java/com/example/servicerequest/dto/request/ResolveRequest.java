package com.example.servicerequest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResolveRequest {

    @NotBlank(message = "Resolution notes are required")
    @Size(max = 2000, message = "Resolution notes must be at most 2000 characters")
    private String resolutionNotes;
}