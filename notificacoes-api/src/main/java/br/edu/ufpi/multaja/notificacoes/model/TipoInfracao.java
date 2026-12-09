package br.edu.ufpi.multaja.notificacoes.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "tipos_infracao")
public class TipoInfracao {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String descricao;

    @Column(name = "valor_base", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorBase;

    @Column(name = "prazo_contestacao_dias", nullable = false)
    private Integer prazoContestacaoDias;

    @Column(name = "peso_reincidencia", nullable = false)
    private Integer pesoReincidencia = 1;

    @Column(nullable = false)
    private Boolean ativo = true;

    public TipoInfracao() {}

    public TipoInfracao(UUID id, String descricao, BigDecimal valorBase, Integer prazoContestacaoDias, Integer pesoReincidencia, Boolean ativo) {
        this.id = id;
        this.descricao = descricao;
        this.valorBase = valorBase;
        this.prazoContestacaoDias = prazoContestacaoDias;
        this.pesoReincidencia = pesoReincidencia;
        this.ativo = ativo;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getValorBase() { return valorBase; }
    public void setValorBase(BigDecimal valorBase) { this.valorBase = valorBase; }
    public Integer getPrazoContestacaoDias() { return prazoContestacaoDias; }
    public void setPrazoContestacaoDias(Integer prazoContestacaoDias) { this.prazoContestacaoDias = prazoContestacaoDias; }
    public Integer getPesoReincidencia() { return pesoReincidencia; }
    public void setPesoReincidencia(Integer pesoReincidencia) { this.pesoReincidencia = pesoReincidencia; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}
