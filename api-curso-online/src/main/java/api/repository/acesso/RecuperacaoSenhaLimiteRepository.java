package api.repository.acesso;

import api.model.acesso.RecuperacaoSenhaLimite;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecuperacaoSenhaLimiteRepository
        extends JpaRepository<RecuperacaoSenhaLimite, String> {
}
