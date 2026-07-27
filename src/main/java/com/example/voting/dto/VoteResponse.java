package com.example.voting.dto;

import com.example.voting.entity.VoteChoice;
import java.time.Instant;

public record VoteResponse(Long id, Long agendaId, String associateId, VoteChoice vote, Instant createdAt) {}
