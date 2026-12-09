package br.edu.ufpi.multaja.notificacoes.client;

import br.edu.ufpi.multaja.notificacoes.client.IdentidadeClient.UnidadeRemota;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

// Descoberta dinâmica via Eureka (sem URL hardcoded!)
@FeignClient(name = "identidade-unidades-api")
public interface IdentidadeFeignClient {

    @GetMapping("/api/internal/unidades/{id}")
    UnidadeRemota buscarUnidadeInterno(@PathVariable("id") UUID id);
}
