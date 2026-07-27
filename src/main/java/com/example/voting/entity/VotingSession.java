package com.example.voting.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "voting_sessions")
public class VotingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agenda_id", nullable = false, unique = true)
    private Agenda agenda;

    @Column(name = "opened_at", nullable = false)
    private Instant openedAt;

    @Column(name = "closes_at", nullable = false)
    private Instant closesAt;

    protected VotingSession() {}

    public VotingSession(Agenda agenda, Instant openedAt, Instant closesAt) {
        this.agenda = agenda;
        this.openedAt = openedAt;
        this.closesAt = closesAt;
    }

    public Long getId() { return id; }
    public Agenda getAgenda() { return agenda; }
    public Instant getOpenedAt() { return openedAt; }
    public Instant getClosesAt() { return closesAt; }
    public boolean isOpen(Instant now) { return !now.isBefore(openedAt) && now.isBefore(closesAt); }
}
