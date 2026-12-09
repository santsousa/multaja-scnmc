package br.edu.ufpi.multaja.notificacoes.service;

import br.edu.ufpi.multaja.notificacoes.client.IdentidadeClient;
import br.edu.ufpi.multaja.notificacoes.client.IdentidadeClient.UnidadeRemota;
import br.edu.ufpi.multaja.notificacoes.dto.NotificacaoDtos.*;
import br.edu.ufpi.multaja.notificacoes.model.*;
import br.edu.ufpi.multaja.notificacoes.repository.ContestacaoRepository;
import br.edu.ufpi.multaja.notificacoes.repository.OcorrenciaRepository;
import br.edu.ufpi.multaja.notificacoes.repository.TipoInfracaoRepository;
import br.edu.ufpi.multaja.notificacoes.security.JwtAuthHelper.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class NotificacaoService {

    private final TipoInfracaoRepository tipoRepo;
    private final OcorrenciaRepository ocorrenciaRepo;
    private final ContestacaoRepository contestacaoRepo;
    private final IdentidadeClient identidadeClient;

    public NotificacaoService(TipoInfracaoRepository tipoRepo,
                              OcorrenciaRepository ocorrenciaRepo,
                              ContestacaoRepository contestacaoRepo,
                              IdentidadeClient identidadeClient) {
        this.tipoRepo = tipoRepo;
        this.ocorrenciaRepo = ocorrenciaRepo;
        this.contestacaoRepo = contestacaoRepo;
        this.identidadeClient = identidadeClient;
    }

    // ==================== TIPOS DE INFRAÇÃO (UC01 / RF02) ====================

    public List<TipoInfracaoResponse> listarTipos() {
        return tipoRepo.findAll().stream().map(this::toTipoResponse).toList();
    }

    public TipoInfracaoResponse criarTipo(TipoInfracaoRequest req) {
        TipoInfracao tipo = new TipoInfracao(
                UUID.randomUUID(),
                req.descricao().trim(),
                req.valorBase(),
                req.prazoContestacaoDias(),
                req.pesoReincidencia() != null ? req.pesoReincidencia() : 1,
                true
        );
        return toTipoResponse(tipoRepo.save(tipo));
    }

    public TipoInfracaoResponse atualizarTipo(UUID id, TipoInfracaoRequest req) {
        TipoInfracao tipo = tipoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de infração não encontrado"));
        tipo.setDescricao(req.descricao().trim());
        tipo.setValorBase(req.valorBase());
        tipo.setPrazoContestacaoDias(req.prazoContestacaoDias());
        if (req.pesoReincidencia() != null) {
            tipo.setPesoReincidencia(req.pesoReincidencia());
        }
        return toTipoResponse(tipoRepo.save(tipo));
    }

    public TipoInfracaoResponse excluirOuInativarTipo(UUID id) {
        TipoInfracao tipo = tipoRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de infração não encontrado"));
        if (ocorrenciaRepo.countByTipoInfracaoId(id) > 0) {
            tipo.setAtivo(false);
            return toTipoResponse(tipoRepo.save(tipo));
        }
        tipoRepo.delete(tipo);
        return toTipoResponse(tipo);
    }

    // ==================== OCORRÊNCIAS ADMIN (UC02 / RF03 / RF04 / RF08) ====================

    public List<OcorrenciaResponse> listarAdmin(UUID unidadeId, String status) {
        return ocorrenciaRepo.findAllByOrderByCriadoEmDesc().stream()
                .filter(o -> unidadeId == null || o.getUnidadeId().equals(unidadeId))
                .filter(o -> status == null || status.isBlank() || o.getStatus().name().equalsIgnoreCase(status))
                .map(this::toOcorrenciaResponse)
                .toList();
    }

    public OcorrenciaResponse buscarAdminPorId(UUID id) {
        Ocorrencia o = ocorrenciaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação não encontrada"));
        return toOcorrenciaResponse(o);
    }

    @Transactional
    public OcorrenciaResponse criarOcorrencia(CriarOcorrenciaRequest req, AuthUser admin) {
        TipoInfracao tipo = tipoRepo.findById(req.tipoInfracaoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de infração não encontrado"));
        if (!Boolean.TRUE.equals(tipo.getAtivo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de infração inativo");
        }

        // Comunicação HTTP com o microsserviço identidade-unidades-api na rede privada Docker
        UnidadeRemota unidade = identidadeClient.buscarUnidade(req.unidadeId());
        if (unidade == null || unidade.proprietarioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unidade sem proprietário ativo vinculado");
        }

        // Regra de Reincidência (RF08): 1ª e 2ª = advertência (R$ 0); 3ª = valorBase; 4ª+ = +50%
        long anteriores = ocorrenciaRepo.countByUnidadeIdAndTipoInfracaoIdAndStatusNot(
                unidade.id(), tipo.getId(), StatusOcorrencia.CANCELADA);
        int numeroOcorrencia = (int) anteriores + 1;
        BigDecimal valorAplicado = calcularValorPorReincidencia(tipo.getValorBase(), numeroOcorrencia);

        Ocorrencia o = new Ocorrencia();
        o.setId(UUID.randomUUID());
        o.setUnidadeId(unidade.id());
        o.setUnidadeLabel(unidade.label());
        o.setProprietarioId(unidade.proprietarioId());
        o.setProprietarioNome(unidade.proprietarioNome());
        o.setAdminEmissorId(admin.id());
        o.setAdminEmissorNome(admin.nome());
        o.setTipoInfracao(tipo);
        o.setDataHora(req.dataHora() != null ? req.dataHora() : LocalDateTime.now());
        o.setDescricao(req.descricao().trim());
        o.setReincidenciaNumero(numeroOcorrencia);
        o.setValorAplicado(valorAplicado);
        o.setStatus(StatusOcorrencia.PENDENTE);
        o.setCriadoEm(LocalDateTime.now());

        if (req.anexos() != null) {
            for (AnexoInput a : req.anexos()) {
                if (a.urlArquivo() != null && !a.urlArquivo().isBlank()) {
                    o.getAnexos().add(new Anexo(
                            UUID.randomUUID(), a.urlArquivo().trim(),
                            a.tipoMime() != null ? a.tipoMime() : "application/octet-stream",
                            OrigemAnexo.OCORRENCIA, o, null
                    ));
                }
            }
        }

        return toOcorrenciaResponse(ocorrenciaRepo.save(o));
    }

    @Transactional
    public OcorrenciaResponse atualizarOcorrencia(UUID id, AtualizarOcorrenciaRequest req) {
        Ocorrencia o = ocorrenciaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação não encontrada"));
        if (o.getStatus() != StatusOcorrencia.PENDENTE || o.getContestacao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente notificações PENDENTES sem contestação podem ser alteradas");
        }
        if (req.tipoInfracaoId() != null) {
            TipoInfracao tipo = tipoRepo.findById(req.tipoInfracaoId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de infração não encontrado"));
            o.setTipoInfracao(tipo);
        }
        if (req.dataHora() != null) {
            o.setDataHora(req.dataHora());
        }
        o.setDescricao(req.descricao().trim());
        if (req.anexos() != null) {
            o.getAnexos().clear();
            for (AnexoInput a : req.anexos()) {
                if (a.urlArquivo() != null && !a.urlArquivo().isBlank()) {
                    o.getAnexos().add(new Anexo(
                            UUID.randomUUID(), a.urlArquivo().trim(),
                            a.tipoMime() != null ? a.tipoMime() : "application/octet-stream",
                            OrigemAnexo.OCORRENCIA, o, null
                    ));
                }
            }
        }
        return toOcorrenciaResponse(ocorrenciaRepo.save(o));
    }

    @Transactional
    public OcorrenciaResponse cancelarOcorrencia(UUID id) {
        Ocorrencia o = ocorrenciaRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação não encontrada"));
        o.setStatus(StatusOcorrencia.CANCELADA);
        return toOcorrenciaResponse(ocorrenciaRepo.save(o));
    }

    // ==================== ANÁLISE DE CONTESTAÇÕES ADMIN (UC03 / RF05) ====================

    public List<ContestacaoResponse> listarContestacoesAdmin(String status) {
        List<Contestacao> lista;
        if (status != null && !status.isBlank()) {
            StatusContestacao st = StatusContestacao.valueOf(status.toUpperCase());
            lista = contestacaoRepo.findByStatusOrderByDataSubmissaoAsc(st);
        } else {
            lista = contestacaoRepo.findAllByOrderByDataSubmissaoDesc();
        }
        return lista.stream().map(this::toContestacaoResponse).toList();
    }

    @Transactional
    public ContestacaoResponse analisarContestacao(UUID contestacaoId, AnalisarContestacaoRequest req, AuthUser admin) {
        Contestacao c = contestacaoRepo.findById(contestacaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contestação não encontrada"));
        if (c.getStatus() != StatusContestacao.AGUARDANDO_ANALISE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta contestação já foi julgada");
        }

        String decisao = req.decisao().trim().toUpperCase();
        if (!decisao.equals("ACEITA") && !decisao.equals("REJEITADA")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Decisão deve ser ACEITA ou REJEITADA");
        }
        if (decisao.equals("REJEITADA") && (req.justificativa() == null || req.justificativa().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Justificativa é obrigatória ao rejeitar uma contestação");
        }

        c.setStatus(StatusContestacao.valueOf(decisao));
        c.setParecerAdmin(req.justificativa() != null ? req.justificativa().trim() : "Contestação deferida e notificação anulada.");
        c.setDataAnalise(LocalDateTime.now());
        c.setAdminAnalistaId(admin.id());
        c.setAdminAnalistaNome(admin.nome());

        if (req.anexos() != null) {
            for (AnexoInput a : req.anexos()) {
                if (a.urlArquivo() != null && !a.urlArquivo().isBlank()) {
                    c.getAnexos().add(new Anexo(
                            UUID.randomUUID(), a.urlArquivo().trim(),
                            a.tipoMime() != null ? a.tipoMime() : "application/octet-stream",
                            OrigemAnexo.PARECER, null, c
                    ));
                }
            }
        }

        Ocorrencia o = c.getOcorrencia();
        if (decisao.equals("ACEITA")) {
            o.setValorAplicado(BigDecimal.ZERO);
        }
        o.setStatus(StatusOcorrencia.ENCERRADA);
        ocorrenciaRepo.save(o);
        return toContestacaoResponse(contestacaoRepo.save(c));
    }

    // ==================== PROPRIETÁRIO (UC04 / UC05 / RF06 / RF07) ====================

    public List<OcorrenciaResponse> listarProprietario(AuthUser proprietario, String status) {
        if (proprietario.unidadeIds().isEmpty()) {
            return List.of();
        }
        return ocorrenciaRepo.findByUnidadeIdInOrderByCriadoEmDesc(proprietario.unidadeIds()).stream()
                .filter(o -> status == null || status.isBlank() || o.getStatus().name().equalsIgnoreCase(status))
                .map(this::toOcorrenciaResponse)
                .toList();
    }

    public OcorrenciaResponse buscarProprietarioPorId(UUID ocorrenciaId, AuthUser proprietario) {
        Ocorrencia o = ocorrenciaRepo.findById(ocorrenciaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação não encontrada"));
        validarPosse(o, proprietario);
        return toOcorrenciaResponse(o);
    }

    @Transactional
    public ContestacaoResponse criarContestacao(UUID ocorrenciaId, ContestacaoRequest req, AuthUser proprietario) {
        Ocorrencia o = ocorrenciaRepo.findById(ocorrenciaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notificação não encontrada"));
        validarPosse(o, proprietario);

        if (o.getStatus() != StatusOcorrencia.PENDENTE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente notificações com status PENDENTE podem ser contestadas");
        }
        if (o.getContestacao() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta notificação já possui uma contestação registrada");
        }

        LocalDate limite = calcularPrazoLimite(o);
        if (LocalDate.now().isAfter(limite)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Prazo de contestação expirado em " + limite);
        }

        Contestacao c = new Contestacao();
        c.setId(UUID.randomUUID());
        c.setOcorrencia(o);
        c.setDataSubmissao(LocalDateTime.now());
        c.setJustificativa(req.justificativa().trim());
        c.setStatus(StatusContestacao.AGUARDANDO_ANALISE);
        c.setPrazoAnalise(LocalDate.now().plusDays(10));

        if (req.anexos() != null) {
            for (AnexoInput a : req.anexos()) {
                if (a.urlArquivo() != null && !a.urlArquivo().isBlank()) {
                    c.getAnexos().add(new Anexo(
                            UUID.randomUUID(), a.urlArquivo().trim(),
                            a.tipoMime() != null ? a.tipoMime() : "application/octet-stream",
                            OrigemAnexo.DEFESA, null, c
                    ));
                }
            }
        }

        o.setStatus(StatusOcorrencia.CONTESTADA);
        o.setContestacao(c);
        ocorrenciaRepo.save(o);
        return toContestacaoResponse(c);
    }

    @Transactional
    public ContestacaoResponse atualizarContestacao(UUID contestacaoId, ContestacaoRequest req, AuthUser proprietario) {
        Contestacao c = contestacaoRepo.findById(contestacaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contestação não encontrada"));
        validarPosse(c.getOcorrencia(), proprietario);
        if (c.getStatus() != StatusContestacao.AGUARDANDO_ANALISE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contestação só pode ser alterada enquanto AGUARDANDO_ANALISE");
        }
        c.setJustificativa(req.justificativa().trim());
        if (req.anexos() != null) {
            c.getAnexos().removeIf(a -> a.getOrigem() == OrigemAnexo.DEFESA);
            for (AnexoInput a : req.anexos()) {
                if (a.urlArquivo() != null && !a.urlArquivo().isBlank()) {
                    c.getAnexos().add(new Anexo(
                            UUID.randomUUID(), a.urlArquivo().trim(),
                            a.tipoMime() != null ? a.tipoMime() : "application/octet-stream",
                            OrigemAnexo.DEFESA, null, c
                    ));
                }
            }
        }
        return toContestacaoResponse(contestacaoRepo.save(c));
    }

    @Transactional
    public void excluirContestacao(UUID contestacaoId, AuthUser proprietario) {
        Contestacao c = contestacaoRepo.findById(contestacaoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contestação não encontrada"));
        Ocorrencia o = c.getOcorrencia();
        validarPosse(o, proprietario);
        if (c.getStatus() != StatusContestacao.AGUARDANDO_ANALISE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contestação só pode ser excluída enquanto AGUARDANDO_ANALISE");
        }
        o.setContestacao(null);
        o.setStatus(StatusOcorrencia.PENDENTE);
        ocorrenciaRepo.save(o);
        contestacaoRepo.delete(c);
    }

    // ==================== INTEGRAÇÃO FINANCEIRA (RNF03) ====================

    public List<OcorrenciaResponse> listarMultasParaIntegracao() {
        return ocorrenciaRepo.findAllByOrderByCriadoEmDesc().stream()
                .filter(o -> o.getValorAplicado().compareTo(BigDecimal.ZERO) > 0)
                .filter(o -> o.getStatus() != StatusOcorrencia.CANCELADA)
                .map(this::toOcorrenciaResponse)
                .toList();
    }

    // ==================== HELPERS ====================

    private void validarPosse(Ocorrencia o, AuthUser proprietario) {
        if (!proprietario.unidadeIds().contains(o.getUnidadeId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Isolamento de dados (RNF04): você não tem permissão para acessar notificações de outra unidade");
        }
    }

    public static BigDecimal calcularValorPorReincidencia(BigDecimal valorBase, int numeroOcorrencia) {
        if (numeroOcorrencia <= 2) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (numeroOcorrencia == 3) {
            return valorBase.setScale(2, RoundingMode.HALF_UP);
        }
        return valorBase.multiply(new BigDecimal("1.50")).setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDate calcularPrazoLimite(Ocorrencia o) {
        int dias = o.getTipoInfracao().getPrazoContestacaoDias() != null
                ? o.getTipoInfracao().getPrazoContestacaoDias() : 5;
        return o.getCriadoEm().toLocalDate().plusDays(dias);
    }

    private TipoInfracaoResponse toTipoResponse(TipoInfracao t) {
        return new TipoInfracaoResponse(t.getId(), t.getDescricao(), t.getValorBase(),
                t.getPrazoContestacaoDias(), t.getPesoReincidencia(), t.getAtivo());
    }

    private AnexoResponse toAnexoResponse(Anexo a) {
        return new AnexoResponse(a.getId(), a.getUrlArquivo(), a.getTipoMime(), a.getOrigem().name());
    }

    private ContestacaoResponse toContestacaoResponse(Contestacao c) {
        return new ContestacaoResponse(
                c.getId(),
                c.getOcorrencia().getId(),
                c.getOcorrencia().getUnidadeLabel(),
                c.getOcorrencia().getTipoInfracao().getDescricao(),
                c.getDataSubmissao(),
                c.getJustificativa(),
                c.getStatus().name(),
                c.getParecerAdmin(),
                c.getDataAnalise(),
                c.getPrazoAnalise(),
                c.getAdminAnalistaNome(),
                c.getAnexos().stream().map(this::toAnexoResponse).toList()
        );
    }

    private OcorrenciaResponse toOcorrenciaResponse(Ocorrencia o) {
        LocalDate limite = calcularPrazoLimite(o);
        long diasRestantes = ChronoUnit.DAYS.between(LocalDate.now(), limite);
        boolean podeContestar = o.getStatus() == StatusOcorrencia.PENDENTE
                && o.getContestacao() == null
                && diasRestantes >= 0;

        return new OcorrenciaResponse(
                o.getId(),
                o.getUnidadeId(),
                o.getUnidadeLabel(),
                o.getProprietarioId(),
                o.getProprietarioNome(),
                o.getAdminEmissorNome(),
                o.getTipoInfracao().getId(),
                o.getTipoInfracao().getDescricao(),
                o.getTipoInfracao().getValorBase(),
                o.getValorAplicado(),
                o.getReincidenciaNumero(),
                o.getValorAplicado().compareTo(BigDecimal.ZERO) > 0,
                o.getDataHora(),
                o.getDescricao(),
                o.getStatus().name(),
                o.getCriadoEm(),
                limite,
                Math.max(diasRestantes, 0),
                podeContestar,
                o.getAnexos().stream().map(this::toAnexoResponse).toList(),
                o.getContestacao() != null ? toContestacaoResponse(o.getContestacao()) : null
        );
    }
}
