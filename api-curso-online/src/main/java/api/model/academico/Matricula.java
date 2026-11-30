package api.model.academico;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "matricula")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_id", nullable = false)
    private Usuario aluno;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id", nullable = false)
    private Curso curso;

    @Column(name = "data_matricula", nullable = false)
    private LocalDate dataMatricula;

    protected Matricula() { }

    public Matricula(
            String numero,
            Usuario aluno,
            Curso curso,
            LocalDate dataMatricula
    ) {
        this.setNumero(numero);
        this.setAluno(aluno);
        this.setCurso(curso);
        this.setDataMatricula(dataMatricula);
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public Usuario getAluno() {
        return aluno;
    }

    public Curso getCurso() {
        return curso;
    }

    public LocalDate getDataMatricula() {
        return dataMatricula;
    }

    // Setters

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public void setAluno(Usuario aluno) {
        this.aluno = aluno;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public void setDataMatricula(LocalDate dataMatricula) {
        this.dataMatricula = dataMatricula;
    }
}