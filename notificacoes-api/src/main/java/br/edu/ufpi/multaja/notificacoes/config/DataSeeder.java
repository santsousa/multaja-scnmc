package br.edu.ufpi.multaja.notificacoes.config;

import br.edu.ufpi.multaja.notificacoes.model.*;
import br.edu.ufpi.multaja.notificacoes.repository.OcorrenciaRepository;
import br.edu.ufpi.multaja.notificacoes.repository.TipoInfracaoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Configuration
public class DataSeeder {

    private static final UUID ADMIN_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PROP_JOAO_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID PROP_MARIA_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID UNIDADE_A101_ID = UUID.fromString("aaaa1111-1111-1111-1111-111111111101");
    private static final UUID UNIDADE_B204_ID = UUID.fromString("bbbb2222-2222-2222-2222-222222222204");

    public static final UUID OCORRENCIA_JOAO_PENDENTE_ID = UUID.fromString("10000000-0000-0000-0000-000000000001");
    public static final UUID OCORRENCIA_JOAO_CONTESTADA_ID = UUID.fromString("10000000-0000-0000-0000-000000000002");
    public static final UUID OCORRENCIA_MARIA_PENDENTE_ID = UUID.fromString("10000000-0000-0000-0000-000000000003");

    @Bean
    CommandLineRunner seedNotificacoes(TipoInfracaoRepository tipoRepo, OcorrenciaRepository ocorrenciaRepo) {
        return args -> {
            if (tipoRepo.count() > 0) {
                return;
            }

            TipoInfracao som = tipoRepo.save(new TipoInfracao(
                    UUID.fromString("90000000-0000-0000-0000-000000000001"),
                    "Som Alto / Barulho após 22h", new BigDecimal("150.00"), 5, 1, true));

            TipoInfracao lixo = tipoRepo.save(new TipoInfracao(
                    UUID.fromString("90000000-0000-0000-0000-000000000002"),
                    "Lixo Fora do Horário / Local Indevido", new BigDecimal("100.00"), 5, 1, true));

            TipoInfracao vaga = tipoRepo.save(new TipoInfracao(
                    UUID.fromString("90000000-0000-0000-0000-000000000003"),
                    "Uso Indevido de Vaga de Garagem", new BigDecimal("200.00"), 5, 1, true));

            // Ocorrência 1: João (Ap 101) — PENDENTE (pronta para contestar)
            Ocorrencia o1 = new Ocorrencia();
            o1.setId(OCORRENCIA_JOAO_PENDENTE_ID);
            o1.setUnidadeId(UNIDADE_A101_ID);
            o1.setUnidadeLabel("Bloco A - Ap 101");
            o1.setProprietarioId(PROP_JOAO_ID);
            o1.setProprietarioNome("João Pedro Santos");
            o1.setAdminEmissorId(ADMIN_ID);
            o1.setAdminEmissorNome("Síndico Carlos Silva");
            o1.setTipoInfracao(lixo);
            o1.setDataHora(LocalDateTime.now().minusDays(1));
            o1.setDescricao("Sacos de lixo deixados no corredor do 1º andar fora do horário de coleta.");
            o1.setReincidenciaNumero(1);
            o1.setValorAplicado(BigDecimal.ZERO);
            o1.setStatus(StatusOcorrencia.PENDENTE);
            o1.setCriadoEm(LocalDateTime.now().minusDays(1));
            o1.getAnexos().add(new Anexo(UUID.randomUUID(), "foto-corredor-101.jpg", "image/jpeg", OrigemAnexo.OCORRENCIA, o1, null));
            ocorrenciaRepo.save(o1);

            // Ocorrência 2: João (Ap 101) — CONTESTADA (pronta para Admin julgar)
            Ocorrencia o2 = new Ocorrencia();
            o2.setId(OCORRENCIA_JOAO_CONTESTADA_ID);
            o2.setUnidadeId(UNIDADE_A101_ID);
            o2.setUnidadeLabel("Bloco A - Ap 101");
            o2.setProprietarioId(PROP_JOAO_ID);
            o2.setProprietarioNome("João Pedro Santos");
            o2.setAdminEmissorId(ADMIN_ID);
            o2.setAdminEmissorNome("Síndico Carlos Silva");
            o2.setTipoInfracao(som);
            o2.setDataHora(LocalDateTime.now().minusDays(2));
            o2.setDescricao("Música alta relatada por vizinhos às 23h15 no sábado.");
            o2.setReincidenciaNumero(3);
            o2.setValorAplicado(new BigDecimal("150.00"));
            o2.setStatus(StatusOcorrencia.CONTESTADA);
            o2.setCriadoEm(LocalDateTime.now().minusDays(2));

            Contestacao c2 = new Contestacao();
            c2.setId(UUID.fromString("20000000-0000-0000-0000-000000000002"));
            c2.setOcorrencia(o2);
            c2.setDataSubmissao(LocalDateTime.now().minusDays(1));
            c2.setJustificativa("Não estávamos no apartamento neste sábado; segue comprovante de viagem.");
            c2.setStatus(StatusContestacao.AGUARDANDO_ANALISE);
            c2.setPrazoAnalise(LocalDate.now().plusDays(9));
            c2.getAnexos().add(new Anexo(UUID.randomUUID(), "comprovante-hotel.pdf", "application/pdf", OrigemAnexo.DEFESA, null, c2));
            o2.setContestacao(c2);
            ocorrenciaRepo.save(o2);

            // Ocorrência 3: Maria (Ap 204) — PENDENTE (para testar isolamento entre João e Maria!)
            Ocorrencia o3 = new Ocorrencia();
            o3.setId(OCORRENCIA_MARIA_PENDENTE_ID);
            o3.setUnidadeId(UNIDADE_B204_ID);
            o3.setUnidadeLabel("Bloco B - Ap 204");
            o3.setProprietarioId(PROP_MARIA_ID);
            o3.setProprietarioNome("Maria Clara Oliveira");
            o3.setAdminEmissorId(ADMIN_ID);
            o3.setAdminEmissorNome("Síndico Carlos Silva");
            o3.setTipoInfracao(vaga);
            o3.setDataHora(LocalDateTime.now().minusHours(6));
            o3.setDescricao("Veículo estacionado parcialmente sobre a vaga do apartamento 203.");
            o3.setReincidenciaNumero(1);
            o3.setValorAplicado(BigDecimal.ZERO);
            o3.setStatus(StatusOcorrencia.PENDENTE);
            o3.setCriadoEm(LocalDateTime.now().minusHours(6));
            ocorrenciaRepo.save(o3);
        };
    }
}
