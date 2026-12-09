package br.edu.ufpi.multaja.identidade.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "unidades")
public class Unidade {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String bloco;

    @Column(nullable = false)
    private String numero;

    public Unidade() {}

    public Unidade(UUID id, String bloco, String numero) {
        this.id = id;
        this.bloco = bloco;
        this.numero = numero;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getBloco() { return bloco; }
    public void setBloco(String bloco) { this.bloco = bloco; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getLabel() {
        return bloco + " - Ap " + numero;
    }
}
