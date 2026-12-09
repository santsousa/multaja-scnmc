package br.edu.ufpi.multaja.notificacoes.repository;

import br.edu.ufpi.multaja.notificacoes.model.Ocorrencia;
import br.edu.ufpi.multaja.notificacoes.model.StatusOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, UUID> {
    List<Ocorrencia> findAllByOrderByCriadoEmDesc();
    List<Ocorrencia> findByUnidadeIdInOrderByCriadoEmDesc(Collection<UUID> unidadeIds);
    long countByTipoInfracaoId(UUID tipoInfracaoId);
    long countByUnidadeIdAndTipoInfracaoIdAndStatusNot(UUID unidadeId, UUID tipoInfracaoId, StatusOcorrencia status);
}
