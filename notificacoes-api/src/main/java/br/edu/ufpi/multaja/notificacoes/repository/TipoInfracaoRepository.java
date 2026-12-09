package br.edu.ufpi.multaja.notificacoes.repository;

import br.edu.ufpi.multaja.notificacoes.model.TipoInfracao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface TipoInfracaoRepository extends JpaRepository<TipoInfracao, UUID> {}
