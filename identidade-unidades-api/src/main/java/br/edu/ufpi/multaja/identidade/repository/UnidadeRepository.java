package br.edu.ufpi.multaja.identidade.repository;

import br.edu.ufpi.multaja.identidade.model.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface UnidadeRepository extends JpaRepository<Unidade, UUID> {}
