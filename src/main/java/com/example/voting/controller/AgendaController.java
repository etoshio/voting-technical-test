package com.example.voting.controller;

import com.example.voting.dto.*;
import com.example.voting.service.AgendaService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/** REST endpoints for agenda, voting session, vote and result operations. */
@RestController
@RequestMapping("/api/v1/agendas")
public class AgendaController {
    private final AgendaService service;

    public AgendaController(AgendaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Cadastrar uma nova pauta")
    /** Creates a new agenda.
     * @param request agenda payload
     * @return HTTP 201 with the created agenda
     */
    public ResponseEntity<AgendaResponse> create(@Valid @RequestBody CreateAgendaRequest request) {
        AgendaResponse response = service.createAgenda(request);
        return ResponseEntity.created(URI.create("/api/v1/agendas/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar pautas")
    /** Lists all agendas. @return registered agendas */
    public List<AgendaResponse> list() {
        return service.listAgendas();
    }

    @GetMapping("/{agendaId}")
    @Operation(summary = "Consultar uma pauta")
    /** Retrieves one agenda. @param agendaId agenda identifier @return agenda data */
    public AgendaResponse get(@PathVariable Long agendaId) {
        return service.getAgenda(agendaId);
    }

    @PostMapping("/{agendaId}/sessions")
    @Operation(summary = "Abrir sessão de votação; duração padrão de 60 segundos")
    /** Opens the voting session for an agenda. @param agendaId agenda identifier @param request optional duration @return HTTP 201 with session data */
    public ResponseEntity<SessionResponse> openSession(
            @PathVariable Long agendaId,
            @Valid @RequestBody(required = false) OpenSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.openSession(agendaId, request));
    }

    @GetMapping("/{agendaId}/sessions")
    @Operation(summary = "Consultar sessão de votação")
    /** Retrieves the voting session. @param agendaId agenda identifier @return session data */
    public SessionResponse getSession(@PathVariable Long agendaId) {
        return service.getSession(agendaId);
    }

    @PostMapping("/{agendaId}/votes")
    @Operation(summary = "Registrar voto SIM/NAO; um voto por associado por pauta")
    /** Registers an associate vote. @param agendaId agenda identifier @param request vote payload @return HTTP 201 with persisted vote */
    public ResponseEntity<VoteResponse> vote(@PathVariable Long agendaId, @Valid @RequestBody CastVoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.castVote(agendaId, request));
    }

    @GetMapping("/{agendaId}/results")
    @Operation(summary = "Contabilizar votos e retornar o resultado")
    /** Returns the current vote count and outcome. @param agendaId agenda identifier @return voting result */
    public VotingResultResponse result(@PathVariable Long agendaId) {
        return service.getResult(agendaId);
    }
}
