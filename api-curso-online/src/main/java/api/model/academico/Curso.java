package api.model.academico;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

@Entity
@Table(name = "curso")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false)
    private String grau;

    @Column(nullable = false)
    private Integer duracao;

    @Enumerated(EnumType.STRING)
    @Column(name = "unidade_duracao", nullable = false)
    private EnumUnidadeDuracao unidadeDuracao;

    @Column(name = "carga_horaria", nullable = false)
    private Integer cargaHoraria;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dono_id", nullable = false)
    private Usuario dono;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusCurso status = StatusCurso.EM_PLANEJAMENTO;

    public StatusCurso getStatus() { return status; }

    public void setStatus(StatusCurso status) { this.status = status; }

    protected Curso() { }

    public Curso(
            String nome,
            String descricao,
            String grau,
            Integer duracao,
            EnumUnidadeDuracao unidadeDuracao,
            Integer cargaHoraria,
            Usuario dono
    ) {
        this.setNome(nome);
        this.setDescricao(descricao);
        this.setGrau(grau);
        this.setDuracao(duracao);
        this.setUnidadeDuracao(unidadeDuracao);
        this.setCargaHoraria(cargaHoraria);
        this.setDono(dono);
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getGrau() {
        return grau;
    }

    public Integer getDuracao() {
        return duracao;
    }

    public EnumUnidadeDuracao getUnidadeDuracao() {
        return unidadeDuracao;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public Usuario getDono() {
        return dono;
    }

    // Setters

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setGrau(String grau) {
        this.grau = grau;
    }

    public void setDuracao(Integer duracao) {
        this.duracao = duracao;
    }

    public void setUnidadeDuracao(EnumUnidadeDuracao unidadeDuracao) {
        this.unidadeDuracao = unidadeDuracao;
    }

    public void setCargaHoraria(Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public void setDono(Usuario dono) {
        this.dono = dono;
    }
}
