package api.model.academico;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "turma")
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dono_id", nullable = false)
    private Usuario dono;

    @Column(nullable = false)
    private String nome;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id")
    private Usuario professor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Modalidade modalidade;

    @Column(name = "periodo_letivo", nullable = false)
    private String periodoLetivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_periodo", nullable = false)
    private EnumTipoPeriodoTurma tipoPeriodo;

    @Enumerated(EnumType.STRING)
    @Column(name = "turno")
    private EnumTurnoTurma turno;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_inicio_aulas", nullable = false)
    private LocalDate dataInicioAulas;

    @Column(name = "data_fim_aulas", nullable = false)
    private LocalDate dataFimAulas;

    @Column(name = "data_fim", nullable = false)
    private LocalDate dataFim;

    @Column(name = "carga_horaria", nullable = false)
    private Integer cargaHoraria;

    @Column(name = "vagas", nullable = false)
    private Integer vagas;

    protected Turma() { }

    public Turma(
        String nome,
        Disciplina disciplina,
        Modalidade modalidade,
        String periodoLetivo,
        EnumTipoPeriodoTurma tipoPeriodo,
        EnumTurnoTurma turno,
        Usuario dono,
        LocalDate dataInicio,
        LocalDate dataInicioAulas,
        LocalDate dataFimAulas,
        LocalDate dataFim,
        Integer cargaHoraria,
        Integer vagas
    ) {
        this.setNome(nome);
        this.setDisciplina(disciplina);
        this.setModalidade(modalidade);
        this.setPeriodoLetivo(periodoLetivo);
        this.setTipoPeriodo(tipoPeriodo);
        this.setTurno(turno);
        this.setDono(dono);
        this.setDataInicio(dataInicio);
        this.setDataInicioAulas(dataInicioAulas);
        this.setDataFimAulas(dataFimAulas);
        this.setDataFim(dataFim);
        this.setCargaHoraria(cargaHoraria);
        this.setVagas(vagas);
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public Usuario getProfessor() {
        return professor;
    }

    public Modalidade getModalidade() {
        return modalidade;
    }

    public String getPeriodoLetivo() {
        return periodoLetivo;
    }

    public EnumTipoPeriodoTurma getTipoPeriodo() {
        return tipoPeriodo;
    }

    public EnumTurnoTurma getTurno() {
        return turno;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataInicioAulas() {
        return dataInicioAulas;
    }

    public LocalDate getDataFimAulas() {
        return dataFimAulas;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public Integer getCargaHoraria() {
        return cargaHoraria;
    }

    public Usuario getDono() {
        return dono;
    }

    public Integer getVagas() {
        return vagas;
    }

    @Transient
    public EnumStatusTurma getStatus() {
        LocalDate hoje = LocalDate.now();

        if (hoje.isBefore(dataInicio)) {
            return EnumStatusTurma.AGENDADA;
        }

        if (hoje.isBefore(dataInicioAulas)) {
            return EnumStatusTurma.PLANEJAMENTO;
        }

        if (!hoje.isAfter(dataFimAulas)) {
            return EnumStatusTurma.EM_ANDAMENTO;
        }

        if (!hoje.isAfter(dataFim)) {
            return EnumStatusTurma.FINALIZACAO;
        }

        return EnumStatusTurma.ENCERRADA;
    }

    // Setters

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setDisciplina(Disciplina disciplina) {
        this.disciplina = disciplina;
    }

    public void setProfessor(Usuario professor) {
        this.professor = professor;
    }

    public void setModalidade(Modalidade modalidade) {
        this.modalidade = modalidade;
    }

    public void setPeriodoLetivo(String periodoLetivo) {
        this.periodoLetivo = periodoLetivo;
    }

    public void setTipoPeriodo(EnumTipoPeriodoTurma tipoPeriodo) {
        this.tipoPeriodo = tipoPeriodo;
    }

    public void setTurno(EnumTurnoTurma turno) {
        this.turno = turno;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public void setDataInicioAulas(LocalDate dataInicioAulas) {
        this.dataInicioAulas = dataInicioAulas;
    }

    public void setDataFimAulas(LocalDate dataFimAulas) {
        this.dataFimAulas = dataFimAulas;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public void setCargaHoraria(Integer cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public void setDono(Usuario dono) {
        this.dono = dono;
    }

    public void setVagas(Integer vagas) {
        this.vagas = vagas;
    }
}