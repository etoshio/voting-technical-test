package com.example.voting.controller;

import com.example.voting.dto.CreateAgendaRequest;
import com.example.voting.repository.AgendaRepository;
import com.example.voting.repository.VoteRepository;
import com.example.voting.repository.VotingSessionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AgendaControllerIT {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired VoteRepository voteRepository;
    @Autowired VotingSessionRepository sessionRepository;
    @Autowired AgendaRepository agendaRepository;

    @BeforeEach
    void clean() {
        voteRepository.deleteAll();
        sessionRepository.deleteAll();
        agendaRepository.deleteAll();
    }

    @Test
    void completeVotingFlowAndRejectDuplicateVote() throws Exception {
        String agendaJson = mvc.perform(post("/api/v1/agendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new CreateAgendaRequest("Pauta A", "Descrição"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long agendaId = mapper.readTree(agendaJson).get("id").asLong();

        mvc.perform(post("/api/v1/agendas/{id}/sessions", agendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"durationSeconds\":120}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.open").value(true));

        String vote = "{\"associateId\":\"A-123\",\"vote\":\"SIM\"}";
        mvc.perform(post("/api/v1/agendas/{id}/votes", agendaId)
                        .contentType(MediaType.APPLICATION_JSON).content(vote))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/agendas/{id}/votes", agendaId)
                        .contentType(MediaType.APPLICATION_JSON).content(vote))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/v1/agendas/{id}/results", agendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yesVotes").value(1))
                .andExpect(jsonPath("$.noVotes").value(0))
                .andExpect(jsonPath("$.result").value("SIM"));
    }

    @Test
    void shouldReturnMobileScreenContract() throws Exception {
        mvc.perform(get("/api/v1/mobile/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("SELECAO"))
                .andExpect(jsonPath("$.itens").isArray());

        mvc.perform(post("/api/v1/mobile/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("SELECAO"));
    }
}
