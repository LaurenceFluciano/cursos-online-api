package api.repository.academico;

import api.model.academico.Turma;
import api.model.academico.EnumStatusEnturmacao;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.time.LocalDate;

public interface TurmaRepository
        extends JpaRepository<Turma, Long> {

    Page<Turma> findAllByDonoId(
            Long donoId,
            Pageable pageable
    );

    @Query(
        value = """
            SELECT DISTINCT t
            FROM Turma t, Enturmacao e
            WHERE e.turma = t
              AND e.matricula.aluno.id = :alunoId
              AND e.status <> :statusCancelado
            """,
        countQuery = """
            SELECT COUNT(DISTINCT t.id)
            FROM Turma t, Enturmacao e
            WHERE e.turma = t
              AND e.matricula.aluno.id = :alunoId
              AND e.status <> :statusCancelado
            """
    )
    Page<Turma> findAllVisiveisAoAluno(
            @Param("alunoId") Long alunoId,
            @Param("statusCancelado") EnumStatusEnturmacao statusCancelado,
            Pageable pageable
    );

    @Query(
        value = """
            SELECT t
            FROM Turma t
            WHERE t.professor.id = :professorId
              AND (
                  (t.dataInicio <= :hoje AND :hoje < t.dataInicioAulas)
                  OR
                  (t.dataInicioAulas <= :hoje AND :hoje <= t.dataFimAulas)
              )
            """,
        countQuery = """
            SELECT COUNT(t.id)
            FROM Turma t
            WHERE t.professor.id = :professorId
              AND (
                  (t.dataInicio <= :hoje AND :hoje < t.dataInicioAulas)
                  OR
                  (t.dataInicioAulas <= :hoje AND :hoje <= t.dataFimAulas)
              )
            """
    )
    Page<Turma> findAllVisiveisAoProfessor(
            @Param("professorId") Long professorId,
            @Param("hoje") LocalDate hoje,
            Pageable pageable
    );

    boolean existsByDisciplinaId(Long disciplinaId);

    @Query("""
        SELECT COUNT(DISTINCT t.id)
        FROM Turma t, GradeCurso g
        WHERE g.curso.id = :cursoId
          AND g.disciplina.id = t.disciplina.id
        """)
    long contarTurmasVinculadasAoCurso(@Param("cursoId") Long cursoId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t
        FROM Turma t
        WHERE t.id = :id
        """)
    Optional<Turma> buscarParaAlteracao(
            @Param("id") Long id
    );
}
