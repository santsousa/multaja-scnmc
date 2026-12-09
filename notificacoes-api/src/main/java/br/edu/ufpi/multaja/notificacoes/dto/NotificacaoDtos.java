package br.edu.ufpi.multaja.notificacoes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class NotificacaoDtos {

    public record AnexoInput(
            @NotBlank String urlArquivo,
            String tipoMime
    ) {}

    public record AnexoResponse(
            UUID id,
            String urlArquivo,
            String tipoMime,
            String origem
    ) {}

    public record TipoInfracaoRequest(
            @NotBlank String descricao,
            @NotNull @Positive BigDecimal valorBase,
            @NotNull @Positive Integer prazoContestacaoDias,
            Integer pesoReincidencia
    ) {}

    public record TipoInfracaoResponse(
            UUID id,
            String descricao,
            BigDecimal valorBase,
            Integer prazoContestacaoDias,
            Integer pesoReincidencia,
            Boolean ativo
    ) {}

    public record CriarOcorrenciaRequest(
            @NotNull UUID unidadeId,
            @NotNull UUID tipoInfracaoId,
            LocalDateTime dataHora,
            @NotBlank String descricao,
            List<AnexoInput> anexos
    ) {}

    public record AtualizarOcorrenciaRequest(
            UUID tipoInfracaoId,
            LocalDateTime dataHora,
            @NotBlank String descricao,
            List<AnexoInput> anexos
    ) {}

    public record ContestacaoRequest(
            @NotBlank String justificativa,
            List<AnexoInput> anexos
    ) {}

    public record AnalisarContestacaoRequest(
            @NotBlank String decisao, // ACEITA ou REJEITADA
            String justificativa,
            List<AnexoInput> anexos
    ) {}

    public record ContestacaoResponse(
            UUID id,
            UUID ocorrenciaId,
            String unidadeLabel,
            String tipoInfracao,
            LocalDateTime dataSubmissao,
            String justificativa,
            String status,
            String parecerAdmin,
            LocalDateTime dataAnalise,
            LocalDate prazoAnalise,
            String adminAnalistaNome,
            List<AnexoResponse> anexos
    ) {}

    public record OcorrenciaResponse(
            UUID id,
            UUID unidadeId,
            String unidadeLabel,
            UUID proprietarioId,
            String proprietarioNome,
            String adminEmissorNome,
            UUID tipoInfracaoId,
            String tipoInfracaoDescricao,
            BigDecimal valorBase,
            BigDecimal valorAplicado,
            Integer reincidenciaNumero,
            boolean multaAplicada,
            LocalDateTime dataHora,
            String descricao,
            String status,
            LocalDateTime criadoEm,
            LocalDate prazoLimiteContestacao,
            long diasRestantesContestacao,
            boolean podeContestar,
            List<AnexoResponse> anexos,
            ContestacaoResponse contestacao
    ) {}
}
