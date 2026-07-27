package com.example.voting.dto;

import java.time.Instant;

public record AgendaResponse(Long id, String title, String description, Instant createdAt) {}
