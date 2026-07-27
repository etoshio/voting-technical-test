package com.example.voting.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.text.Normalizer;
import java.util.Locale;

public enum VoteChoice {
    SIM,
    NAO;

    @JsonCreator
    public static VoteChoice fromJson(String value) {
        if (value == null) {
            return null;
        }
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "SIM" -> SIM;
            case "NAO" -> NAO;
            default -> throw new IllegalArgumentException("Vote must be 'Sim' or 'Não'");
        };
    }

    @JsonValue
    public String toJson() {
        return this == SIM ? "Sim" : "Não";
    }
}
