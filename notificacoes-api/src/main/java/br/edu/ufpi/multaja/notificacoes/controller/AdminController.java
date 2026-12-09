package br.edu.ufpi.multaja.notificacoes.controller;

import br.edu.ufpi.multaja.notificacoes.dto.NotificacaoDtos.*;
import br.edu.ufpi.multaja.notificacoes.security.JwtAuthHelper;
import br.edu.ufpi.multaja.notificacoes.security.JwtAuthHelper.AuthUser;
import br.edu.ufpi.multaja.notificacoes.service.NotificacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final NotificacaoService service;
    private final JwtAuthHelper jwtAuth;

    public AdminController(NotificacaoService service, JwtAuthHelper jwtAuth) {
        this.service = service;
        this.jwtAuth = jwtAuth;
    }

    // ---- Tipos de Infração (UC01) ----
    @GetMapping("/tipos-infracao")
    public List<TipoInfracaoResponse> listarTipos(@RequestHeader(value = "Authorization", required = false) String auth) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.listarTipos();
    }

    @PostMapping("/tipos-infracao")
    public ResponseEntity<TipoInfracaoResponse> criarTipo(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody TipoInfracaoRequest req) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarTipo(req));
    }

    @PutMapping("/tipos-infracao/{id}")
    public TipoInfracaoResponse atualizarTipo(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody TipoInfracaoRequest req) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.atualizarTipo(id, req);
    }

    @DeleteMapping("/tipos-infracao/{id}")
    public TipoInfracaoResponse excluirOuInativarTipo(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.excluirOuInativarTipo(id);
    }

    // ---- Notificações / Ocorrências (UC02) ----
    @GetMapping("/notificacoes")
    public List<OcorrenciaResponse> listarNotificacoes(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestParam(required = false) UUID unidadeId,
            @RequestParam(required = false) String status) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.listarAdmin(unidadeId, status);
    }

    @GetMapping("/notificacoes/{id}")
    public OcorrenciaResponse buscarNotificacao(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.buscarAdminPorId(id);
    }

    @PostMapping("/notificacoes")
    public ResponseEntity<OcorrenciaResponse> criarNotificacao(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody CriarOcorrenciaRequest req) {
        AuthUser admin = jwtAuth.exigirPerfil(auth, "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarOcorrencia(req, admin));
    }

    @PutMapping("/notificacoes/{id}")
    public OcorrenciaResponse atualizarNotificacao(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody AtualizarOcorrenciaRequest req) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.atualizarOcorrencia(id, req);
    }

    @DeleteMapping("/notificacoes/{id}")
    public OcorrenciaResponse cancelarNotificacao(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.cancelarOcorrencia(id);
    }

    // ---- Contestações (UC03) ----
    @GetMapping("/contestacoes")
    public List<ContestacaoResponse> listarContestacoes(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestParam(required = false) String status) {
        jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.listarContestacoesAdmin(status);
    }

    @PatchMapping("/contestacoes/{id}/analisar")
    public ContestacaoResponse analisarContestacao(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody AnalisarContestacaoRequest req) {
        AuthUser admin = jwtAuth.exigirPerfil(auth, "ADMIN");
        return service.analisarContestacao(id, req, admin);
    }
}
