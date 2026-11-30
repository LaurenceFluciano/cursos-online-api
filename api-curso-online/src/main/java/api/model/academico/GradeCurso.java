package api.model.academico;

import jakarta.persistence.*;

@Entity
@Table(name = "grade_curso")
public class GradeCurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @Column(nullable = false)
    private Integer fase;

    @Column(name = "carga_horaria", nullable = false)
    private Integer cargaHoraria;

    protected GradeCurso() { }

    public GradeCurso(
            Curso curso,
            Disciplina disciplina,
            Integer fase,
            Integer cargaHoraria
    ) {
        this.setCurso(curso);
        this.setDisciplina(disciplina);
        this.setFase(fase);
        this.setCargaHoraria(cargaHoraria);
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Curso getCurso() {
        return curso;
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public Integer getFase() {
        return fase;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    // Setters

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public void setDisciplina(Disciplina disciplina) {
        this.disciplina = disciplina;
    }

    public void setFase(Integer fase) {
        this.fase = fase;
    }

    public void setCargaHoraria(Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }
}