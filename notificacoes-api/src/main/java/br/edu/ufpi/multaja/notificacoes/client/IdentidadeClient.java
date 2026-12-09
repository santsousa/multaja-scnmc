package br.edu.ufpi.multaja.notificacoes.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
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

    private final RestClient restClient;
    private final String baseUrl;

    public IdentidadeClient(@Value("${identidade.api.url}") String baseUrl) {
        this.restClient = RestClient.create();
        this.baseUrl = baseUrl;
    }

    public UnidadeRemota buscarUnidade(UUID unidadeId) {
        try {
            return restClient.get()
                    .uri(baseUrl + "/api/internal/unidades/" + unidadeId)
                    .retrieve()
                    .body(UnidadeRemota.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidade não encontrada no serviço de identidade");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Serviço identidade-unidades-api indisponível no momento (isolamento de falhas): " + e.getMessage());
        }
    }
}
