package br.edu.ufpi.multaja.identidade.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "titularidades")
public class Titularidade {

    @Id
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Usuario proprietario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "unidade_id", nullable = false)
    private Unidade unidade;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    public Titularidade() {}

    public Titularidade(UUID id, Usuario proprietario, Unidade unidade, LocalDate dataInicio, LocalDate dataFim) {
        this.id = id;
        this.proprietario = proprietario;
        this.unidade = unidade;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public UUID getId() { return id; }
    public Usuario getProprietario() { return proprietario; }
    public Unidade getUnidade() { return unidade; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
}
