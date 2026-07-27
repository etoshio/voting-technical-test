package com.example.voting.controller;

import com.example.voting.dto.AgendaResponse;
import com.example.voting.mobile.MobileScreen;
import com.example.voting.service.AgendaService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Exposes JSON screen contracts consumed by the mobile client described in the technical challenge.
 * Callback URLs are built from externalized configuration so the same application can run locally or in the cloud.
 */
@RestController
@RequestMapping("/api/v1/mobile")
public class MobileController {
    private final AgendaService agendaService;
    private final String callbackBaseUrl;

    public MobileController(AgendaService agendaService, @Value("${app.callback-base-url:http://localhost:8080}") String callbackBaseUrl) {
        this.agendaService = agendaService;
        this.callbackBaseUrl = callbackBaseUrl.replaceAll("/$", "");
    }

    @RequestMapping(value = "/home", method = {RequestMethod.GET, RequestMethod.POST})
    @Operation(summary = "Tela inicial no formato SELECAO definido no anexo 1")
    /** Builds the mobile home screen. @return selection screen */
    public MobileScreen home() {
        List<MobileScreen.Item> items = new ArrayList<>();
        items.add(MobileScreen.Item.selection("Cadastrar nova pauta", url("/api/v1/mobile/agendas/new"), Map.of()));
        items.add(MobileScreen.Item.selection("Selecionar pauta", url("/api/v1/mobile/agendas"), Map.of()));
        return new MobileScreen("SELECAO", "Votações", items, null, null);
    }

    @PostMapping("/agendas/new")
    @Operation(summary = "Formulário mobile para cadastro de pauta")
    /** Builds the agenda creation form. @return form screen */
    public MobileScreen newAgendaForm() {
        return new MobileScreen(
                "FORMULARIO",
                "Nova pauta",
                List.of(
                        MobileScreen.Item.text("Informe os dados da pauta."),
                        MobileScreen.Item.inputText("title", "Título", ""),
                        MobileScreen.Item.inputText("description", "Descrição", "")
                ),
                new MobileScreen.Action("Cadastrar", url("/api/v1/agendas"), Map.of()),
                new MobileScreen.Action("Cancelar", url("/api/v1/mobile/home"), Map.of())
        );
    }

    @PostMapping("/agendas")
    @Operation(summary = "Tela mobile de seleção de pautas")
    /** Builds the agenda selection screen. @return selection screen */
    public MobileScreen agendaSelection() {
        List<MobileScreen.Item> items = agendaService.listAgendas().stream()
                .map(a -> MobileScreen.Item.selection(a.title(), url("/api/v1/mobile/agendas/" + a.id()), Map.of("agendaId", a.id())))
                .toList();
        return new MobileScreen("SELECAO", "Selecione uma pauta", items, null, null);
    }

    @PostMapping("/agendas/{agendaId}")
    @Operation(summary = "Tela de ações da pauta")
    /** Builds available actions for an agenda. @param agendaId agenda identifier @return selection screen */
    public MobileScreen agendaActions(@PathVariable Long agendaId) {
        AgendaResponse agenda = agendaService.getAgenda(agendaId);
        return new MobileScreen(
                "SELECAO",
                agenda.title(),
                List.of(
                        MobileScreen.Item.selection("Abrir sessão", url("/api/v1/mobile/agendas/" + agendaId + "/open-session"), Map.of("agendaId", agendaId)),
                        MobileScreen.Item.selection("Votar", url("/api/v1/mobile/agendas/" + agendaId + "/vote"), Map.of("agendaId", agendaId)),
                        MobileScreen.Item.selection("Ver resultado", url("/api/v1/mobile/agendas/" + agendaId + "/result"), Map.of("agendaId", agendaId))
                ),
                null,
                null
        );
    }

    @PostMapping("/agendas/{agendaId}/open-session")
    /** Builds the session opening form. @param agendaId agenda identifier @return form screen */
    public MobileScreen openSessionForm(@PathVariable Long agendaId) {
        return new MobileScreen(
                "FORMULARIO",
                "Abrir sessão",
                List.of(
                        MobileScreen.Item.text("Informe a duração em segundos. Se vazio, a API REST usa 60 segundos por padrão."),
                        MobileScreen.Item.inputNumber("durationSeconds", "Duração (segundos)", 60)
                ),
                new MobileScreen.Action("Abrir", url("/api/v1/agendas/" + agendaId + "/sessions"), Map.of()),
                new MobileScreen.Action("Cancelar", url("/api/v1/mobile/agendas/" + agendaId), Map.of("agendaId", agendaId))
        );
    }

    @PostMapping("/agendas/{agendaId}/vote")
    /** Builds the voting form. @param agendaId agenda identifier @return form screen */
    public MobileScreen voteForm(@PathVariable Long agendaId) {
        return new MobileScreen(
                "FORMULARIO",
                "Registrar voto",
                List.of(
                        MobileScreen.Item.inputText("associateId", "ID do associado", ""),
                        MobileScreen.Item.inputText("cpf", "CPF (opcional quando integração desligada)", ""),
                        MobileScreen.Item.text("No campo voto informe SIM ou NAO."),
                        MobileScreen.Item.inputText("vote", "Voto", "SIM")
                ),
                new MobileScreen.Action("Votar", url("/api/v1/agendas/" + agendaId + "/votes"), Map.of()),
                new MobileScreen.Action("Cancelar", url("/api/v1/mobile/agendas/" + agendaId), Map.of("agendaId", agendaId))
        );
    }

    @PostMapping("/agendas/{agendaId}/result")
    /** Builds a result screen from the current vote totals. @param agendaId agenda identifier @return form-compatible result screen */
    public MobileScreen result(@PathVariable Long agendaId) {
        var result = agendaService.getResult(agendaId);
        String text = "SIM: " + result.yesVotes() + " | NAO: " + result.noVotes()
                + " | Total: " + result.totalVotes() + " | Resultado: " + result.result();
        return new MobileScreen(
                "FORMULARIO",
                "Resultado da votação",
                List.of(MobileScreen.Item.text(text)),
                null,
                new MobileScreen.Action("Voltar", url("/api/v1/mobile/agendas/" + agendaId), Map.of("agendaId", agendaId))
        );
    }

    private String url(String path) {
        return callbackBaseUrl + path;
    }
}
