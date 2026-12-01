package api.repository.academico;
import api.model.academico.GradeCurso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.*;
public interface GradeCursoRepository extends JpaRepository<GradeCurso, Long> {
    List<GradeCurso> findAllByCursoId(Long cursoId);
    Optional<GradeCurso> findByIdAndCursoId(Long id, Long cursoId);
    boolean existsByCursoId(Long cursoId);

    @Query("""
        SELECT COALESCE(SUM(g.cargaHoraria), 0)
        FROM GradeCurso g
        WHERE g.curso.id = :cursoId
        """)
    Long somarCargaHorariaPorCursoId(
            @Param("cursoId") Long cursoId
    );

    boolean existsByCursoIdAndDisciplinaId(
        Long cursoId,
        Long disciplinaId
    );

    boolean existsByCursoIdAndDisciplinaIdAndIdNot(
            Long cursoId,
            Long disciplinaId,
            Long id
    );
}
