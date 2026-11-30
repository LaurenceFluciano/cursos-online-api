package api.repository.acesso;

import api.model.acesso.OperacaoPendente;
import api.model.acesso.TipoOperacao;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OperacaoPendenteRepository extends JpaRepository<OperacaoPendente, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT o
        FROM OperacaoPendente o
        WHERE o.usuario.id = :usuarioId
          AND o.tipoOperacao = :tipoOperacao
          AND o.concluidoEm IS NULL
        ORDER BY o.id DESC
        """)
    Optional<OperacaoPendente> buscarAtivaParaAtualizacao(
            @Param("usuarioId") Long usuarioId,
            @Param("tipoOperacao") TipoOperacao tipoOperacao
    );

    boolean existsByUsuarioIdAndTipoOperacaoAndConcluidoEmIsNull(
            Long usuarioId,
            TipoOperacao tipoOperacao
    );
}
