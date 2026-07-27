package com.example.voting.service;

/**
 * Defines the contract used to verify whether an associate is eligible to participate in a vote.
 *
 * <p>The abstraction keeps the voting use case independent from the external eligibility provider,
 * allowing the integration to be replaced, disabled or mocked without changing the domain flow.</p>
 */
public interface AssociateEligibilityService {

    /**
     * Verifies whether the associate identified by the supplied CPF is allowed to vote.
     *
     * @param cpf normalized CPF containing only digits; may be {@code null} when CPF validation is disabled
     * @return {@code true} when the associate is eligible to vote; {@code false} otherwise
     */
    boolean canVote(String cpf);
}
