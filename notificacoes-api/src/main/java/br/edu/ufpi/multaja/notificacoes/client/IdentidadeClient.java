package br.edu.ufpi.multaja.notificacoes.client;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Component
public class IdentidadeClient {

    public record UnidadeRemota(
            UUID id,
            String bloco,
            String numero,
            String label,
            UUID proprietarioId,
            String proprietarioNome,
            String proprietarioEmail
    ) {}

    private final IdentidadeFeignClient feignClient;

    public IdentidadeClient(IdentidadeFeignClient feignClient) {
        this.feignClient = feignClient;
    }

    @CircuitBreaker(name = "identidade", fallbackMethod = "buscarUnidadeFallback")
    public UnidadeRemota buscarUnidade(UUID unidadeId) {
        return feignClient.buscarUnidadeInterno(unidadeId);
    }

    // Plano B (Fallback) acionado automaticamente pelo Resilience4j Circuit Breaker
    public UnidadeRemota buscarUnidadeFallback(UUID unidadeId, Throwable causa) {
        if (causa instanceof FeignException.NotFound) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidade não encontrada no serviço de identidade");
        }
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Circuit Breaker (Resilience4j): serviço identidade-unidades-api indisponível no momento — fallback acionado ("
                        + causa.getClass().getSimpleName() + ")");
    }
}
