package api.model.academico;

import jakarta.persistence.*;

@Entity
@Table(name = "planejamento")
public class Planejamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "turma_id",
        nullable = false,
        unique = true
    )
    private Turma turma;

    @Column(columnDefinition = "TEXT")
    private String objetivos;

    @Column(columnDefinition = "TEXT")
    private String metodologia;

    @Column(name = "conteudo_programatico", columnDefinition = "TEXT")
    private String conteudoProgramatico;

    @Column(name = "criterios_avaliacao", columnDefinition = "TEXT")
    private String criteriosAvaliacao;

    protected Planejamento() { }

    public Planejamento(
            Turma turma,
            String objetivos,
            String metodologia,
            String conteudoProgramatico,
            String criteriosAvaliacao
    ) {
        this.turma = turma;
        this.objetivos = objetivos;
        this.metodologia = metodologia;
        this.conteudoProgramatico = conteudoProgramatico;
        this.criteriosAvaliacao = criteriosAvaliacao;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Turma getTurma() {
        return turma;
    }

    public String getObjetivos() {
        return objetivos;
    }

    public String getMetodologia() {
        return metodologia;
    }

    public String getConteudoProgramatico() {
        return conteudoProgramatico;
    }

    public String getCriteriosAvaliacao() {
        return criteriosAvaliacao;
    }

    // Setters

    public void setObjetivos(String objetivos) {
        this.objetivos = objetivos;
    }

    public void setMetodologia(String metodologia) {
        this.metodologia = metodologia;
    }

    public void setConteudoProgramatico(String conteudoProgramatico) {
        this.conteudoProgramatico = conteudoProgramatico;
    }

    public void setCriteriosAvaliacao(String criteriosAvaliacao) {
        this.criteriosAvaliacao = criteriosAvaliacao;
    }
}