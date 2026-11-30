package api.repository.academico;

import api.model.academico.Planejamento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlanejamentoRepository
        extends JpaRepository<Planejamento, Long> {

    Optional<Planejamento> findByTurmaId(
            Long turmaId
    );

    boolean existsByTurmaId(
            Long turmaId
    );
}