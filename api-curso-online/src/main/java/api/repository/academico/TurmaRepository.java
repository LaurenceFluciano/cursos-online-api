package api.repository.academico;

import api.model.academico.Turma;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TurmaRepository
        extends JpaRepository<Turma, Long> {

    Page<Turma> findAllByDonoId(
            Long donoId,
            Pageable pageable
    );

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