package br.edu.ufpi.multaja.notificacoes.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "ocorrencias")
public class Ocorrencia {

    @Id
    private UUID id;

    @Column(name = "unidade_id", nullable = false)
    private UUID unidadeId;

    @Column(name = "unidade_label", nullable = false)
    private String unidadeLabel;

    @Column(name = "proprietario_id", nullable = false)
    private UUID proprietarioId;

    @Column(name = "proprietario_nome", nullable = false)
    private String proprietarioNome;

    @Column(name = "admin_emissor_id", nullable = false)
    private UUID adminEmissorId;

    @Column(name = "admin_emissor_nome", nullable = false)
    private String adminEmissorNome;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_infracao_id", nullable = false)
    private TipoInfracao tipoInfracao;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "valor_aplicado", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorAplicado;

    @Column(name = "reincidencia_numero", nullable = false)
    private Integer reincidenciaNumero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusOcorrencia status;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @OneToOne(mappedBy = "ocorrencia", cascade = CascadeType.ALL, orphanRemoval = true)
    private Contestacao contestacao;

    @OneToMany(mappedBy = "ocorrencia", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Anexo> anexos = new ArrayList<>();

    public Ocorrencia() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUnidadeId() { return unidadeId; }
    public void setUnidadeId(UUID unidadeId) { this.unidadeId = unidadeId; }
    public String getUnidadeLabel() { return unidadeLabel; }
    public void setUnidadeLabel(String unidadeLabel) { this.unidadeLabel = unidadeLabel; }
    public UUID getProprietarioId() { return proprietarioId; }
    public void setProprietarioId(UUID proprietarioId) { this.proprietarioId = proprietarioId; }
    public String getProprietarioNome() { return proprietarioNome; }
    public void setProprietarioNome(String proprietarioNome) { this.proprietarioNome = proprietarioNome; }
    public UUID getAdminEmissorId() { return adminEmissorId; }
    public void setAdminEmissorId(UUID adminEmissorId) { this.adminEmissorId = adminEmissorId; }
    public String getAdminEmissorNome() { return adminEmissorNome; }
    public void setAdminEmissorNome(String adminEmissorNome) { this.adminEmissorNome = adminEmissorNome; }
    public TipoInfracao getTipoInfracao() { return tipoInfracao; }
    public void setTipoInfracao(TipoInfracao tipoInfracao) { this.tipoInfracao = tipoInfracao; }
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getValorAplicado() { return valorAplicado; }
    public void setValorAplicado(BigDecimal valorAplicado) { this.valorAplicado = valorAplicado; }
    public Integer getReincidenciaNumero() { return reincidenciaNumero; }
    public void setReincidenciaNumero(Integer reincidenciaNumero) { this.reincidenciaNumero = reincidenciaNumero; }
    public StatusOcorrencia getStatus() { return status; }
    public void setStatus(StatusOcorrencia status) { this.status = status; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
    public Contestacao getContestacao() { return contestacao; }
    public void setContestacao(Contestacao contestacao) { this.contestacao = contestacao; }
    public List<Anexo> getAnexos() { return anexos; }
    public void setAnexos(List<Anexo> anexos) { this.anexos = anexos; }
}
