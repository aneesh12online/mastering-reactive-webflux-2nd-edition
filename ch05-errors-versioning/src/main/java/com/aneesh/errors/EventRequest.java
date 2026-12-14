package com.aneesh.errors;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record EventRequest(
        @NotBlank String name,
        @NotBlank String venue,
        @Min(1) @Max(5000) int capacity) { }
