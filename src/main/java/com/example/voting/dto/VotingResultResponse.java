package com.example.voting.dto;

public record VotingResultResponse(
        Long agendaId,
        String agendaTitle,
        long yesVotes,
        long noVotes,
        long totalVotes,
        Result result
) {
    public enum Result { SIM, NAO, EMPATE, SEM_VOTOS }
}
