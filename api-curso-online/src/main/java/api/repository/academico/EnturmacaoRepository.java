package api.repository.academico;

import api.model.academico.Enturmacao;
import api.model.academico.EnumStatusEnturmacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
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

        long countByTurmaIdAndStatusIn(
                Long turmaId,
                Collection<EnumStatusEnturmacao> status
        );
}