package com.example.voting.repository;

import com.example.voting.entity.Agenda;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Persistence contract for {@link Agenda} entities.
 *
 * <p>Basic CRUD operations are inherited from {@link JpaRepository}.</p>
 */
public interface AgendaRepository extends JpaRepository<Agenda, Long> {
}
