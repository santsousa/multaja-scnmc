package br.edu.ufpi.multaja.notificacoes.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contestacoes")
public class Contestacao {

    @Id
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "ocorrencia_id", nullable = false, unique = true)
    private Ocorrencia ocorrencia;

    @Column(name = "data_submissao", nullable = false)
    private LocalDateTime dataSubmissao;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String justificativa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusContestacao status;

    @Column(name = "parecer_admin", columnDefinition = "TEXT")
    private String parecerAdmin;

    @Column(name = "data_analise")
    private LocalDateTime dataAnalise;

    @Column(name = "prazo_analise", nullable = false)
    private LocalDate prazoAnalise;

    @Column(name = "admin_analista_id")
    private UUID adminAnalistaId;

    @Column(name = "admin_analista_nome")
    private String adminAnalistaNome;

    @OneToMany(mappedBy = "contestacao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Anexo> anexos = new ArrayList<>();

    public Contestacao() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Ocorrencia getOcorrencia() { return ocorrencia; }
    public void setOcorrencia(Ocorrencia ocorrencia) { this.ocorrencia = ocorrencia; }
    public LocalDateTime getDataSubmissao() { return dataSubmissao; }
    public void setDataSubmissao(LocalDateTime dataSubmissao) { this.dataSubmissao = dataSubmissao; }
    public String getJustificativa() { return justificativa; }
    public void setJustificativa(String justificativa) { this.justificativa = justificativa; }
    public StatusContestacao getStatus() { return status; }
    public void setStatus(StatusContestacao status) { this.status = status; }
    public String getParecerAdmin() { return parecerAdmin; }
    public void setParecerAdmin(String parecerAdmin) { this.parecerAdmin = parecerAdmin; }
    public LocalDateTime getDataAnalise() { return dataAnalise; }
    public void setDataAnalise(LocalDateTime dataAnalise) { this.dataAnalise = dataAnalise; }
    public LocalDate getPrazoAnalise() { return prazoAnalise; }
    public void setPrazoAnalise(LocalDate prazoAnalise) { this.prazoAnalise = prazoAnalise; }
    public UUID getAdminAnalistaId() { return adminAnalistaId; }
    public void setAdminAnalistaId(UUID adminAnalistaId) { this.adminAnalistaId = adminAnalistaId; }
    public String getAdminAnalistaNome() { return adminAnalistaNome; }
    public void setAdminAnalistaNome(String adminAnalistaNome) { this.adminAnalistaNome = adminAnalistaNome; }
    public List<Anexo> getAnexos() { return anexos; }
    public void setAnexos(List<Anexo> anexos) { this.anexos = anexos; }
}
