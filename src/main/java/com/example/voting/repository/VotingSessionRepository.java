package com.example.voting.repository;

import com.example.voting.entity.VotingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Persistence contract for voting sessions associated with agendas.
 */
public interface VotingSessionRepository extends JpaRepository<VotingSession, Long> {

    /**
     * Finds the voting session associated with an agenda.
     *
     * @param agendaId identifier of the agenda
     * @return the session when it exists, otherwise {@link Optional#empty()}
     */
    Optional<VotingSession> findByAgendaId(Long agendaId);

    /**
     * Checks whether a voting session has already been created for an agenda.
     *
     * @param agendaId identifier of the agenda
     * @return {@code true} when a session exists
     */
    boolean existsByAgendaId(Long agendaId);
}
