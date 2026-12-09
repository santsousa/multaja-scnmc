package br.edu.ufpi.multaja.identidade.controller;

import br.edu.ufpi.multaja.identidade.dto.AuthDtos.LoginRequest;
import br.edu.ufpi.multaja.identidade.dto.AuthDtos.LoginResponse;
import br.edu.ufpi.multaja.identidade.service.AuthUnidadeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthUnidadeService service;

    public AuthController(AuthUnidadeService service) {
        this.service = service;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(service.autenticar(request));
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "identidade-unidades-api", "status", "UP");
    }
}
