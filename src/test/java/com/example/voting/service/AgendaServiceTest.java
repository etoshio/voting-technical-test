package com.example.voting.service;

import com.example.voting.dto.OpenSessionRequest;
import com.example.voting.dto.VotingResultResponse;
import com.example.voting.entity.Agenda;
import com.example.voting.entity.VoteChoice;
import com.example.voting.exception.BusinessException;
import com.example.voting.repository.AgendaRepository;
import com.example.voting.repository.VoteRepository;
import com.example.voting.repository.VotingSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendaServiceTest {
    @Mock AgendaRepository agendaRepository;
    @Mock VotingSessionRepository sessionRepository;
    @Mock VoteRepository voteRepository;
    @Mock AssociateEligibilityService eligibilityService;

    private AgendaService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-01-01T12:00:00Z"), ZoneOffset.UTC);
        service = new AgendaService(agendaRepository, sessionRepository, voteRepository, eligibilityService, clock);
    }

    @Test
    void shouldCalculateYesResult() {
        Agenda agenda = new Agenda("Pauta", "Desc", Instant.now());
        when(agendaRepository.findById(1L)).thenReturn(Optional.of(agenda));
        when(voteRepository.countByAgendaIdAndChoice(1L, VoteChoice.SIM)).thenReturn(10L);
        when(voteRepository.countByAgendaIdAndChoice(1L, VoteChoice.NAO)).thenReturn(4L);

        VotingResultResponse result = service.getResult(1L);

        assertEquals(10, result.yesVotes());
        assertEquals(4, result.noVotes());
        assertEquals(VotingResultResponse.Result.SIM, result.result());
    }

    @Test
    void shouldRejectSecondSession() {
        Agenda agenda = new Agenda("Pauta", "Desc", Instant.now());
        when(agendaRepository.findById(1L)).thenReturn(Optional.of(agenda));
        when(sessionRepository.existsByAgendaId(1L)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.openSession(1L, new OpenSessionRequest(60L)));

        assertEquals(409, ex.getStatus().value());
    }
}
