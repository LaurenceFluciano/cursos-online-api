package api.repository.academico;

import api.model.academico.Matricula;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MatriculaRepository
        extends JpaRepository<Matricula, Long> {

    Page<Matricula> findAllByCursoId(
            Long cursoId,
            Pageable pageable
    );

    Optional<Matricula> findByIdAndCursoId(
            Long id,
            Long cursoId
    );

    boolean existsByCursoId(Long cursoId);
}
