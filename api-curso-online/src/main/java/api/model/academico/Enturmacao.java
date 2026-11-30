package api.model.academico;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(
    name = "enturmacao",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"matricula_id", "turma_id"}
        )
    }
)
public class Enturmacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matricula_id", nullable = false)
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "turma_id", nullable = false)
    private Turma turma;

    @Column(name = "data_enturmacao", nullable = false)
    private LocalDate dataEnturmacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnumStatusEnturmacao status = EnumStatusEnturmacao.ENTURMADO;

    protected Enturmacao() { }

    public Enturmacao(
            Matricula matricula,
            Turma turma,
            LocalDate dataEnturmacao
    ) {
        this.setMatricula(matricula);
        this.setTurma(turma);
        this.setDataEnturmacao(dataEnturmacao);
    }

    // Métodos

    public void iniciar() {
        this.status = EnumStatusEnturmacao.CURSANDO;
    }

    public void aprovar() {
        this.status = EnumStatusEnturmacao.APROVADO;
    }

    public void reprovar() {
        this.status = EnumStatusEnturmacao.REPROVADO;
    }

    public void afastar() {
        this.status = EnumStatusEnturmacao.AFASTADO;
    }

    public void cancelar() {
        this.status = EnumStatusEnturmacao.CANCELADO;
    }

    public void retornar() {
        this.status = EnumStatusEnturmacao.CURSANDO;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Matricula getMatricula() {
        return matricula;
    }

    public Turma getTurma() {
        return turma;
    }

    public LocalDate getDataEnturmacao() {
        return dataEnturmacao;
    }

    public EnumStatusEnturmacao getStatus() {
        return status;
    }

    // Setters

    public void setMatricula(Matricula matricula) {
        this.matricula = matricula;
    }

    public void setTurma(Turma turma) {
        this.turma = turma;
    }

    public void setDataEnturmacao(LocalDate dataEnturmacao) {
        this.dataEnturmacao = dataEnturmacao;
    }
}