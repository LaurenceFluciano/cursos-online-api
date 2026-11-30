package api.repository.acesso;

import api.model.acesso.AvisoSegurancaEnvio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface AvisoSegurancaEnvioRepository
        extends JpaRepository<AvisoSegurancaEnvio, Long> {

    long countByUsuarioIdAndEnviadoEmAfter(Long usuarioId, Instant desde);

    Optional<AvisoSegurancaEnvio> findFirstByUsuarioIdOrderByEnviadoEmDesc(
            Long usuarioId
    );
}
