package api.repository.acesso;

import api.model.acesso.RegistroPendente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroPendenteRepository extends JpaRepository<RegistroPendente, Long> {
}
