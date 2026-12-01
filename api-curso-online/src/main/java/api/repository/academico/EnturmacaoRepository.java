package api.repository.academico;

import api.model.academico.Enturmacao;
import api.model.academico.EnumStatusEnturmacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EnturmacaoRepository
        extends JpaRepository<Enturmacao, Long> {

        Page<Enturmacao> findAllByTurmaId(
                Long turmaId,
                Pageable pageable
        );

        Optional<Enturmacao> findByIdAndTurmaId(
                Long id,
                Long turmaId
        );

        boolean existsByMatriculaIdAndTurmaId(Long matriculaId, Long turmaId);

        boolean existsByMatriculaId(Long matriculaId);

        boolean existsByTurmaId(Long turmaId);

        boolean existsByTurmaIdAndMatricula_Aluno_IdAndStatusNot(
                Long turmaId,
                Long alunoId,
                EnumStatusEnturmacao status
        );

        Page<Enturmacao> findAllByTurmaIdAndMatricula_Aluno_IdNotAndStatusNot(
                Long turmaId,
                Long alunoId,
                EnumStatusEnturmacao status,
                Pageable pageable
        );

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
            SELECT e
            FROM Enturmacao e
            WHERE e.turma.id = :turmaId
              AND e.status = :status
            """)
        List<Enturmacao> bloquearEnturmadosPorTurmaEStatus(
                @Param("turmaId") Long turmaId,
                @Param("status") EnumStatusEnturmacao status
        );

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
            SELECT e
            FROM Enturmacao e
            WHERE e.id IN :ids
              AND e.turma.id = :turmaId
            """)
        List<Enturmacao> bloquearPorIdsETurma(
                @Param("ids") Collection<Long> ids,
                @Param("turmaId") Long turmaId
        );

        long countByTurmaIdAndStatusIn(
                Long turmaId,
                Collection<EnumStatusEnturmacao> status
        );
}
