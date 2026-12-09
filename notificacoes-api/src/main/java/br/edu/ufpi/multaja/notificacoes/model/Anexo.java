package br.edu.ufpi.multaja.notificacoes.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "anexos")
public class Anexo {

    @Id
    private UUID id;

    @Column(name = "url_arquivo", nullable = false)
    private String urlArquivo;

    @Column(name = "tipo_mime", nullable = false)
    private String tipoMime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrigemAnexo origem;

    @ManyToOne
    @JoinColumn(name = "ocorrencia_id")
    private Ocorrencia ocorrencia;

    @ManyToOne
    @JoinColumn(name = "contestacao_id")
    private Contestacao contestacao;

    public Anexo() {}

    public Anexo(UUID id, String urlArquivo, String tipoMime, OrigemAnexo origem, Ocorrencia ocorrencia, Contestacao contestacao) {
        this.id = id;
        this.urlArquivo = urlArquivo;
        this.tipoMime = tipoMime;
        this.origem = origem;
        this.ocorrencia = ocorrencia;
        this.contestacao = contestacao;
    }

    public UUID getId() { return id; }
    public String getUrlArquivo() { return urlArquivo; }
    public String getTipoMime() { return tipoMime; }
    public OrigemAnexo getOrigem() { return origem; }
    public Ocorrencia getOcorrencia() { return ocorrencia; }
    public Contestacao getContestacao() { return contestacao; }
}
