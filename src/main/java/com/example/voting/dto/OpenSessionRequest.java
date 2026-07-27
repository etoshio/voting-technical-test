package com.example.voting.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record OpenSessionRequest(
        @Min(1) @Max(86400) Long durationSeconds
) {}
