package com.example.voting.service;

import com.example.voting.dto.*;
import com.example.voting.entity.*;
import com.example.voting.exception.BusinessException;
import com.example.voting.exception.NotFoundException;
import com.example.voting.repository.AgendaRepository;
import com.example.voting.repository.VoteRepository;
import com.example.voting.repository.VotingSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Coordinates the core voting use cases: agenda creation, session management, vote registration
 * and vote result calculation.
 */
@Service
public class AgendaService {
    private static final Logger log = LoggerFactory.getLogger(AgendaService.class);
    private static final long DEFAULT_DURATION_SECONDS = 60;

    private final AgendaRepository agendaRepository;
    private final VotingSessionRepository sessionRepository;
    private final VoteRepository voteRepository;
    private final AssociateEligibilityService eligibilityService;
    private final Clock clock;

    public AgendaService(AgendaRepository agendaRepository,
                         VotingSessionRepository sessionRepository,
                         VoteRepository voteRepository,
                         AssociateEligibilityService eligibilityService,
                         Clock clock) {
        this.agendaRepository = agendaRepository;
        this.sessionRepository = sessionRepository;
        this.voteRepository = voteRepository;
        this.eligibilityService = eligibilityService;
        this.clock = clock;
    }

    @Transactional
    /** Creates and persists a new agenda.
     * @param request agenda data
     * @return persisted agenda representation
     */
    public AgendaResponse createAgenda(CreateAgendaRequest request) {
        Agenda saved = agendaRepository.save(new Agenda(request.title().trim(), request.description().trim(), clock.instant()));
        log.info("Agenda created: id={}", saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    /** Lists all registered agendas.
     * @return registered agendas
     */
    public List<AgendaResponse> listAgendas() {
        return agendaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    /** Retrieves an agenda by identifier.
     * @param agendaId agenda identifier
     * @return agenda representation
     * @throws NotFoundException when the agenda does not exist
     */
    public AgendaResponse getAgenda(Long agendaId) {
        return toResponse(findAgenda(agendaId));
    }

    @Transactional
    /** Opens a voting session for an agenda. Uses 60 seconds when no duration is supplied.
     * @param agendaId agenda identifier
     * @param request optional session duration
     * @return created voting session
     * @throws BusinessException when a session already exists
     */
    public SessionResponse openSession(Long agendaId, OpenSessionRequest request) {
        Agenda agenda = findAgenda(agendaId);
        if (sessionRepository.existsByAgendaId(agendaId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Voting session already exists for this agenda");
        }

        long seconds = request == null || request.durationSeconds() == null
                ? DEFAULT_DURATION_SECONDS
                : request.durationSeconds();
        Instant openedAt = clock.instant();
        VotingSession session = sessionRepository.save(new VotingSession(agenda, openedAt, openedAt.plusSeconds(seconds)));
        log.info("Voting session opened: agendaId={}, closesAt={}", agendaId, session.getClosesAt());
        return toSessionResponse(session);
    }

    @Transactional(readOnly = true)
    /** Retrieves the voting session for an agenda.
     * @param agendaId agenda identifier
     * @return voting session representation
     * @throws NotFoundException when no session exists
     */
    public SessionResponse getSession(Long agendaId) {
        VotingSession session = sessionRepository.findByAgendaId(agendaId)
                .orElseThrow(() -> new NotFoundException("Voting session not found for agenda " + agendaId));
        return toSessionResponse(session);
    }

    @Transactional
    /** Registers one vote for an associate on an open voting session.
     * @param agendaId agenda identifier
     * @param request associate and vote data
     * @return persisted vote representation
     * @throws BusinessException when the session is closed, the associate already voted or is not eligible
     */
    public VoteResponse castVote(Long agendaId, CastVoteRequest request) {
        Agenda agenda = findAgenda(agendaId);
        VotingSession session = sessionRepository.findByAgendaId(agendaId)
                .orElseThrow(() -> new BusinessException(HttpStatus.CONFLICT, "Voting session has not been opened"));

        Instant now = clock.instant();
        if (!session.isOpen(now)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Voting session is closed");
        }
        if (voteRepository.existsByAgendaIdAndAssociateId(agendaId, request.associateId().trim())) {
            throw new BusinessException(HttpStatus.CONFLICT, "Associate has already voted on this agenda");
        }
        if (!eligibilityService.canVote(normalizeCpf(request.cpf()))) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "Associate is not eligible to vote");
        }

        try {
            Vote saved = voteRepository.saveAndFlush(new Vote(
                    agenda,
                    request.associateId().trim(),
                    normalizeCpf(request.cpf()),
                    request.vote(),
                    now));
            log.info("Vote registered: agendaId={}, associateId={}", agendaId, request.associateId());
            return new VoteResponse(saved.getId(), agendaId, saved.getAssociateId(), saved.getChoice(), saved.getCreatedAt());
        } catch (DataIntegrityViolationException ex) {
            // The unique database constraint is the final protection against concurrent duplicate votes.
            throw new BusinessException(HttpStatus.CONFLICT, "Associate has already voted on this agenda");
        }
    }

    @Transactional(readOnly = true)
    /** Calculates the current voting result for an agenda.
     * @param agendaId agenda identifier
     * @return vote totals and resulting outcome
     * @throws NotFoundException when the agenda does not exist
     */
    public VotingResultResponse getResult(Long agendaId) {
        Agenda agenda = findAgenda(agendaId);
        long yes = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.SIM);
        long no = voteRepository.countByAgendaIdAndChoice(agendaId, VoteChoice.NAO);
        long total = yes + no;

        VotingResultResponse.Result result = total == 0
                ? VotingResultResponse.Result.SEM_VOTOS
                : yes == no ? VotingResultResponse.Result.EMPATE
                : yes > no ? VotingResultResponse.Result.SIM
                : VotingResultResponse.Result.NAO;

        return new VotingResultResponse(agendaId, agenda.getTitle(), yes, no, total, result);
    }

    private Agenda findAgenda(Long agendaId) {
        return agendaRepository.findById(agendaId)
                .orElseThrow(() -> new NotFoundException("Agenda not found: " + agendaId));
    }

    private AgendaResponse toResponse(Agenda agenda) {
        return new AgendaResponse(agenda.getId(), agenda.getTitle(), agenda.getDescription(), agenda.getCreatedAt());
    }

    private SessionResponse toSessionResponse(VotingSession session) {
        return new SessionResponse(session.getId(), session.getAgenda().getId(), session.getOpenedAt(), session.getClosesAt(), session.isOpen(clock.instant()));
    }

    private String normalizeCpf(String cpf) {
        return cpf == null || cpf.isBlank() ? null : cpf.replaceAll("\\D", "");
    }
}
