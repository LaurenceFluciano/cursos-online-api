package api.service.acesso;

import api.model.acesso.RecuperacaoSenhaLimite;
import api.repository.acesso.RecuperacaoSenhaLimiteRepository;
import api.repository.identidade.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class RecuperacaoSenhaLimiteService {

    private final RecuperacaoSenhaLimiteRepository limiteRepository;
    private final UsuarioRepository usuarioRepository;

    public RecuperacaoSenhaLimiteService(
            RecuperacaoSenhaLimiteRepository limiteRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.limiteRepository = limiteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public boolean registrarEnvioSePermitido(
            String emailNormalizado,
            Long usuarioId,
            Instant agora
    ) {
        usuarioRepository.buscarPorIdParaAtualizacao(usuarioId)
                .orElseThrow(() -> new IllegalStateException(
                        "Usuario associado ao limite nao existe."
                ));

        RecuperacaoSenhaLimite limite = limiteRepository
                .findById(emailNormalizado)
                .orElseGet(() -> new RecuperacaoSenhaLimite(
                        emailNormalizado,
                        usuarioId
                ));

        if (!limite.registrarEnvioSePermitido(agora)) {
            return false;
        }

        limiteRepository.save(limite);
        return true;
    }
}
