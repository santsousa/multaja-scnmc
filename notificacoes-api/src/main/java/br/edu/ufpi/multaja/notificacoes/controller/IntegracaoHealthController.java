package br.edu.ufpi.multaja.notificacoes.controller;

import br.edu.ufpi.multaja.notificacoes.dto.NotificacaoDtos.OcorrenciaResponse;
import br.edu.ufpi.multaja.notificacoes.service.NotificacaoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class IntegracaoHealthController {

    private final NotificacaoService service;

    public IntegracaoHealthController(NotificacaoService service) {
        this.service = service;
    }

    @GetMapping("/integracao/multas")
    public List<OcorrenciaResponse> listarMultasFinanceiro() {
        return service.listarMultasParaIntegracao();
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("service", "notificacoes-api", "status", "UP");
    }
}
