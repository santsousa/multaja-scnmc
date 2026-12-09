package br.edu.ufpi.multaja.notificacoes.controller;

import br.edu.ufpi.multaja.notificacoes.dto.NotificacaoDtos.ContestacaoRequest;
import br.edu.ufpi.multaja.notificacoes.dto.NotificacaoDtos.ContestacaoResponse;
import br.edu.ufpi.multaja.notificacoes.dto.NotificacaoDtos.OcorrenciaResponse;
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
@RequestMapping("/api/proprietario")
public class ProprietarioController {

    private final NotificacaoService service;
    private final JwtAuthHelper jwtAuth;

    public ProprietarioController(NotificacaoService service, JwtAuthHelper jwtAuth) {
        this.service = service;
        this.jwtAuth = jwtAuth;
    }

    @GetMapping("/notificacoes")
    public List<OcorrenciaResponse> listarMinhasNotificacoes(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestParam(required = false) String status) {
        AuthUser prop = jwtAuth.exigirPerfil(auth, "PROPRIETARIO");
        return service.listarProprietario(prop, status);
    }

    @GetMapping("/notificacoes/{id}")
    public OcorrenciaResponse buscarDetalhes(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth) {
        AuthUser prop = jwtAuth.exigirPerfil(auth, "PROPRIETARIO");
        return service.buscarProprietarioPorId(id, prop);
    }

    @PostMapping("/notificacoes/{id}/contestar")
    public ResponseEntity<ContestacaoResponse> contestar(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody ContestacaoRequest req) {
        AuthUser prop = jwtAuth.exigirPerfil(auth, "PROPRIETARIO");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criarContestacao(id, req, prop));
    }

    @PutMapping("/contestacoes/{id}")
    public ContestacaoResponse atualizarContestacao(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody ContestacaoRequest req) {
        AuthUser prop = jwtAuth.exigirPerfil(auth, "PROPRIETARIO");
        return service.atualizarContestacao(id, req, prop);
    }

    @DeleteMapping("/contestacoes/{id}")
    public ResponseEntity<Void> excluirContestacao(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth) {
        AuthUser prop = jwtAuth.exigirPerfil(auth, "PROPRIETARIO");
        service.excluirContestacao(id, prop);
        return ResponseEntity.noContent().build();
    }
}
