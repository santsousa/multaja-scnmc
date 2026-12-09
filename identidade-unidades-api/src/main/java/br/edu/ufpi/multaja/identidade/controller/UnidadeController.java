package br.edu.ufpi.multaja.identidade.controller;

import br.edu.ufpi.multaja.identidade.dto.AuthDtos.UnidadeResponse;
import br.edu.ufpi.multaja.identidade.security.JwtService;
import br.edu.ufpi.multaja.identidade.service.AuthUnidadeService;
import io.jsonwebtoken.Claims;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UnidadeController {

    private final AuthUnidadeService service;
    private final JwtService jwtService;

    public UnidadeController(AuthUnidadeService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }

    @GetMapping("/unidades")
    public List<UnidadeResponse> listarUnidades(@RequestHeader(value = "Authorization", required = false) String auth) {
        Claims claims = validar(auth);
        String perfil = claims.get("perfil", String.class);
        if ("ADMIN".equals(perfil)) {
            return service.listarTodasUnidades();
        }
        return service.listarUnidadesDoProprietario(UUID.fromString(claims.getSubject()));
    }

    @GetMapping("/unidades/{id}")
    public UnidadeResponse buscarPorId(
            @PathVariable UUID id,
            @RequestHeader(value = "Authorization", required = false) String auth) {
        Claims claims = validar(auth);
        UnidadeResponse unidade = service.buscarUnidadePorId(id);
        String perfil = claims.get("perfil", String.class);
        if (!"ADMIN".equals(perfil)) {
            UUID userId = UUID.fromString(claims.getSubject());
            if (!userId.equals(unidade.proprietarioId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado à unidade de outro proprietário");
            }
        }
        return unidade;
    }

    // Endpoint interno consumido pelo microsserviço notificacoes-api via rede privada Docker
    @GetMapping("/internal/unidades/{id}")
    public UnidadeResponse buscarInternoPorId(@PathVariable UUID id) {
        return service.buscarUnidadePorId(id);
    }

    @GetMapping("/internal/proprietarios/{usuarioId}/unidades")
    public List<UnidadeResponse> listarInternoPorProprietario(@PathVariable UUID usuarioId) {
        return service.listarUnidadesDoProprietario(usuarioId);
    }

    private Claims validar(String auth) {
        try {
            return jwtService.validarToken(auth);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token JWT inválido ou ausente");
        }
    }
}
