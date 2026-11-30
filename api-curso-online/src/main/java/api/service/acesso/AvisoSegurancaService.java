package api.service.acesso;

import api.model.acesso.AvisoSegurancaEnvio;
import api.model.identidade.Usuario;
import api.repository.acesso.AvisoSegurancaEnvioRepository;
import api.repository.identidade.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class AvisoSegurancaService {

    private final AvisoSegurancaEnvioRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final EnviarCodigoAcessoService enviarCodigoAcessoService;
    private final Clock relogio;
    private final int maxEnvios;
    private final Duration janela;
    private final Duration intervaloMinimo;

    public AvisoSegurancaService(
            AvisoSegurancaEnvioRepository repository,
            UsuarioRepository usuarioRepository,
            EnviarCodigoAcessoService enviarCodigoAcessoService,
            Clock relogio,
            @Value("${seguranca.aviso.max-envios:3}") int maxEnvios,
            @Value("${seguranca.aviso.janela:1h}") Duration janela,
            @Value("${seguranca.aviso.intervalo-minimo:15m}")
            Duration intervaloMinimo
    ) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.enviarCodigoAcessoService = enviarCodigoAcessoService;
        this.relogio = relogio;
        this.maxEnvios = maxEnvios;
        this.janela = janela;
        this.intervaloMinimo = intervaloMinimo;
    }

    @Transactional
    public void enviarSePermitido(Usuario usuario) {
        Usuario destinatario = usuarioRepository
                .buscarPorIdParaAtualizacao(usuario.getId())
                .orElseThrow(() -> new IllegalStateException(
                        "Usuario associado ao aviso nao existe."
                ));
        Instant agora = relogio.instant();
        boolean intervaloRespeitado = repository
                .findFirstByUsuarioIdOrderByEnviadoEmDesc(destinatario.getId())
                .map(AvisoSegurancaEnvio::getEnviadoEm)
                .map(enviadoEm -> !agora.isBefore(
                        enviadoEm.plus(intervaloMinimo)
                ))
                .orElse(true);

        if (!intervaloRespeitado
                || repository.countByUsuarioIdAndEnviadoEmAfter(
                        destinatario.getId(),
                        agora.minus(janela)
                ) >= maxEnvios) {
            return;
        }

        enviarCodigoAcessoService.enviarAvisoSeguranca(
                destinatario.getEmail()
        );
        repository.save(new AvisoSegurancaEnvio(destinatario, agora));
    }
}
