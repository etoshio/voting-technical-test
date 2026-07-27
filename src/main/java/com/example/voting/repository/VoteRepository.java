package com.example.voting.repository;

import com.example.voting.entity.Vote;
import com.example.voting.entity.VoteChoice;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence contract for votes and vote-counting operations.
 */
public interface VoteRepository extends JpaRepository<Vote, Long> {

    /**
     * Checks whether an associate has already voted on a specific agenda.
     *
     * @param agendaId identifier of the agenda
     * @param associateId unique identifier of the associate
     * @return {@code true} when a vote already exists for the associate and agenda
     */
    boolean existsByAgendaIdAndAssociateId(Long agendaId, String associateId);

    /**
     * Counts votes of a specific choice for an agenda.
     *
     * @param agendaId identifier of the agenda
     * @param choice vote choice to count
     * @return number of matching votes
     */
    long countByAgendaIdAndChoice(Long agendaId, VoteChoice choice);

    /**
     * Counts all votes registered for an agenda.
     *
     * @param agendaId identifier of the agenda
     * @return total number of votes for the agenda
     */
    long countByAgendaId(Long agendaId);
}
