package com.example.voting.dto;

import com.example.voting.entity.VoteChoice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CastVoteRequest(
        @NotBlank @Size(max = 64) String associateId,
        @Pattern(regexp = "^$|\\d{11}$", message = "cpf must contain exactly 11 digits") String cpf,
        @NotNull VoteChoice vote
) {}
