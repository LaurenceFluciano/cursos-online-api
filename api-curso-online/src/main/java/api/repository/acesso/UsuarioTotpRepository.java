package api.repository.acesso;

import api.model.acesso.UsuarioTotp;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioTotpRepository
        extends JpaRepository<UsuarioTotp, Long> {

    boolean existsByIdAndAtivadoEmIsNotNull(Long id);
}