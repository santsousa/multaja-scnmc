package br.edu.ufpi.multaja.identidade.repository;

import br.edu.ufpi.multaja.identidade.model.Titularidade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TitularidadeRepository extends JpaRepository<Titularidade, UUID> {
    List<Titularidade> findByProprietarioIdAndDataFimIsNull(UUID proprietarioId);
    Optional<Titularidade> findFirstByUnidadeIdAndDataFimIsNull(UUID unidadeId);
}
