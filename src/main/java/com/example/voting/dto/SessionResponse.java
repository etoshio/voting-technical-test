package com.example.voting.dto;

import java.time.Instant;

public record SessionResponse(Long id, Long agendaId, Instant openedAt, Instant closesAt, boolean open) {}
