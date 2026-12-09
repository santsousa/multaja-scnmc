package br.edu.ufpi.multaja.notificacoes.repository;

import br.edu.ufpi.multaja.notificacoes.model.Contestacao;
import br.edu.ufpi.multaja.notificacoes.model.StatusContestacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ContestacaoRepository extends JpaRepository<Contestacao, UUID> {
    List<Contestacao> findByStatusOrderByDataSubmissaoAsc(StatusContestacao status);
    List<Contestacao> findAllByOrderByDataSubmissaoDesc();
}
