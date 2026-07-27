package com.example.voting.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "votes", uniqueConstraints = @UniqueConstraint(name = "uk_vote_agenda_associate", columnNames = {"agenda_id", "associate_id"}),
       indexes = {@Index(name = "idx_vote_agenda_choice", columnList = "agenda_id, choice")})
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agenda_id", nullable = false)
    private Agenda agenda;

    @Column(name = "associate_id", nullable = false, length = 64)
    private String associateId;

    @Column(name = "associate_cpf", length = 11)
    private String associateCpf;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private VoteChoice choice;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Vote() {}

    public Vote(Agenda agenda, String associateId, String associateCpf, VoteChoice choice, Instant createdAt) {
        this.agenda = agenda;
        this.associateId = associateId;
        this.associateCpf = associateCpf;
        this.choice = choice;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Agenda getAgenda() { return agenda; }
    public String getAssociateId() { return associateId; }
    public String getAssociateCpf() { return associateCpf; }
    public VoteChoice getChoice() { return choice; }
    public Instant getCreatedAt() { return createdAt; }
}
