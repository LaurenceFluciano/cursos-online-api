package api.repository.academico;

import api.model.academico.GradeHorarioTurma;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.List;
import java.util.Optional;

public interface GradeHorarioTurmaRepository
        extends JpaRepository<GradeHorarioTurma, Long> {

    List<GradeHorarioTurma> findAllByTurmaId(
            Long turmaId
    );

    Optional<GradeHorarioTurma> findByIdAndTurmaId(
            Long id,
            Long turmaId
    );

    @Query("""
        SELECT COUNT(h)
        FROM GradeHorarioTurma h
        WHERE h.turma.id = :turmaId
          AND h.diaSemana = :diaSemana
          AND h.horaInicio < :horaFim
          AND h.horaFim > :horaInicio
          AND (:ignorarId IS NULL OR h.id <> :ignorarId)
        """)
    long contarSobreposicoes(
            @Param("turmaId") Long turmaId,
            @Param("diaSemana") DayOfWeek diaSemana,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFim") LocalTime horaFim,
            @Param("ignorarId") Long ignorarId
    );

    @Query("""
        SELECT h
        FROM GradeHorarioTurma h
        JOIN FETCH h.turma t
        WHERE t.professor.id = :professorId
          AND t.id <> :turmaId
          AND h.diaSemana = :diaSemana
          AND h.horaInicio < :horaFim
          AND h.horaFim > :horaInicio
          AND t.dataInicioAulas <= :dataFimAulas
          AND t.dataFimAulas >= :dataInicioAulas
        """)
    List<GradeHorarioTurma> buscarPossiveisConflitosProfessor(
            @Param("professorId") Long professorId,
            @Param("turmaId") Long turmaId,
            @Param("diaSemana") DayOfWeek diaSemana,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFim") LocalTime horaFim,
            @Param("dataInicioAulas") LocalDate dataInicioAulas,
            @Param("dataFimAulas") LocalDate dataFimAulas
    );
}