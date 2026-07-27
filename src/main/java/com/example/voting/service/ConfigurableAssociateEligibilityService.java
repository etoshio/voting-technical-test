package com.example.voting.service;

import com.example.voting.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Configurable implementation of associate eligibility validation.
 * Calls the external CPF eligibility API when enabled and keeps the dependency optional for local execution.
 */
@Service
public class ConfigurableAssociateEligibilityService implements AssociateEligibilityService {
    private static final Logger log = LoggerFactory.getLogger(ConfigurableAssociateEligibilityService.class);

    private final boolean enabled;
    private final RestClient client;

    public ConfigurableAssociateEligibilityService(
            RestClient.Builder builder,
            @Value("${app.eligibility.enabled:false}") boolean enabled,
            @Value("${app.eligibility.base-url:https://user-info.herokuapp.com}") String baseUrl) {
        this.enabled = enabled;
        this.client = builder.baseUrl(baseUrl).build();
    }

    @Override
    public boolean canVote(String cpf) {
        if (!enabled) {
            return true;
        }
        if (cpf == null || cpf.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CPF is required while eligibility integration is enabled");
        }
        try {
            Map<?, ?> body = client.get().uri("/users/{cpf}", cpf).retrieve().body(Map.class);
            Object status = body == null ? null : body.get("status");
            return "ABLE_TO_VOTE".equals(status);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Invalid CPF according to eligibility service");
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Eligibility service unavailable", ex);
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "Eligibility service unavailable");
        }
    }
}
