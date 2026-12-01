package api.service.acesso;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.OptionalLong;

import api.dto.acesso.*;
import api.model.acesso.UsuarioCredencial;
import api.model.acesso.UsuarioTotp;
import api.repository.acesso.UsuarioTotpRepository;

import api.security.ContaBloqueadaException;
import api.security.CredenciaisInvalidasException;
import api.security.QrCodeSvg;
import api.security.Totp;
import api.security.TotpCriptografia;

import api.service.RegraDeNegocioException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TotpService {

    private static final String EMISSOR = "EduBeans";

    private static final Duration VALIDADE_CONFIGURACAO =
            Duration.ofMinutes(10);

    private final UsuarioTotpRepository repository;

    private final UsuarioCredencialService credencialService;

    private final TotpCriptografia criptografia;

    private final PasswordEncoder passwordEncoder;

    private final Clock relogio;

    private final int maxTentativas;

    private final Duration bloqueio;

    public TotpService(
            UsuarioTotpRepository repository,
            UsuarioCredencialService credencialService,
            TotpCriptografia criptografia,
            PasswordEncoder passwordEncoder,
            Clock relogio,

            @Value("${seguranca.login.max-tentativas:5}")
            int maxTentativas,

            @Value("${seguranca.login.bloqueio:15m}")
            Duration bloqueio
    ) {
        this.repository = repository;
        this.credencialService = credencialService;
        this.criptografia = criptografia;
        this.passwordEncoder = passwordEncoder;
        this.relogio = relogio;
        this.maxTentativas = maxTentativas;
        this.bloqueio = bloqueio;
    }

    public boolean estaAtivo(Long idUsuario) {

        return repository.existsByIdAndAtivadoEmIsNotNull(
                idUsuario
        );
    }

    public TotpStatusResponse consultarStatus(Long idUsuario) {

        return repository.findById(idUsuario)
                .map(totp -> new TotpStatusResponse(
                        totp.isAtivo(),
                        totp.getAtivadoEm()
                ))
                .orElseGet(() ->
                        new TotpStatusResponse(false, null)
                );
    }

    @Transactional(
        noRollbackFor = CredenciaisInvalidasException.class
    )
    public TotpConfiguracaoResponse configurar(
            Long idUsuario,
            TotpConfigurarRequest request
    ) {

        UsuarioCredencial credencial =
                buscarCredencial(idUsuario);

        Instant agora = relogio.instant();

        conferirBloqueio(credencial, agora);

        exigirSenha(
                credencial,
                request.senha(),
                agora
        );

        UsuarioTotp totp = repository
                .findById(idUsuario)
                .orElse(null);

        if (totp != null && totp.isAtivo()) {

            throw new RegraDeNegocioException(
                    "O segundo fator já está ativo."
            );
        }

        String segredo = Totp.novoSegredo();

        String segredoCriptografado =
                criptografia.criptografar(segredo);

        if (totp == null) {

            totp = new UsuarioTotp(
                    credencial.getUsuario(),
                    segredoCriptografado,
                    agora
            );

        } else {

            totp.preparar(
                    segredoCriptografado,
                    agora
            );
        }

        repository.save(totp);

        String uri = Totp.uri(
                EMISSOR,
                credencial.getUsuario().getEmail(),
                segredo
        );

        return new TotpConfiguracaoResponse(
                segredo,
                uri,
                QrCodeSvg.gerar(uri)
        );
    }

    @Transactional(
        noRollbackFor = CredenciaisInvalidasException.class
    )
    public TotpStatusResponse ativar(
            Long idUsuario,
            TotpAtivarRequest request
    ) {

        UsuarioCredencial credencial =
                buscarCredencial(idUsuario);

        Instant agora = relogio.instant();

        conferirBloqueio(credencial, agora);

        UsuarioTotp totp = buscarTotp(idUsuario);

        if (totp.isAtivo()) {

            throw new RegraDeNegocioException(
                    "O segundo fator já está ativo."
            );
        }

        Instant expiracao = totp.getConfiguradoEm()
                .plus(VALIDADE_CONFIGURACAO);

        if (!agora.isBefore(expiracao)) {

            throw new RegraDeNegocioException(
                    "A configuração expirou. Gere outro QR Code."
            );
        }

        if (!validarCodigo(
                totp,
                request.codigo(),
                agora
        )) {

            registrarFalha(credencial, agora);
        }

        totp.ativar(agora);

        return new TotpStatusResponse(
                true,
                totp.getAtivadoEm()
        );
    }

    @Transactional(
        noRollbackFor = CredenciaisInvalidasException.class
    )
    public void desativar(
            Long idUsuario,
            TotpDesativarRequest request
    ) {

        UsuarioCredencial credencial =
                buscarCredencial(idUsuario);

        Instant agora = relogio.instant();

        conferirBloqueio(credencial, agora);

        UsuarioTotp totp = buscarTotp(idUsuario);

        if (!totp.isAtivo()) {

            throw new RegraDeNegocioException(
                    "O segundo fator não está ativo."
            );
        }

        exigirSenha(
                credencial,
                request.senha(),
                agora
        );

        if (!validarCodigo(
                totp,
                request.codigo(),
                agora
        )) {

            registrarFalha(credencial, agora);
        }

        repository.delete(totp);
    }

    /*
     * Executado durante o login, dentro da
     * transação iniciada pelo AuthService.
     */
    @Transactional(
        propagation =
            org.springframework.transaction.annotation
                .Propagation.MANDATORY
    )
    public boolean validarSegundoFator(
            Long idUsuario,
            String codigo,
            Instant agora
    ) {

        // Garante o bloqueio da credencial.
        buscarCredencial(idUsuario);

        UsuarioTotp totp = repository
                .findById(idUsuario)
                .orElse(null);

        if (totp == null || !totp.isAtivo()) {
            return false;
        }

        return validarCodigo(
                totp,
                codigo,
                agora
        );
    }

    private boolean validarCodigo(
            UsuarioTotp totp,
            String codigo,
            Instant agora
    ) {

        String segredo = criptografia.descriptografar(
                totp.getSegredoCriptografado()
        );

        OptionalLong passo = Totp.verificar(
                segredo,
                codigo,
                agora
        );

        if (passo.isEmpty()) {
            return false;
        }

        if (totp.passoJaUtilizado(passo.getAsLong())) {
            return false;
        }

        totp.registrarPasso(passo.getAsLong());

        return true;
    }

    private void exigirSenha(
            UsuarioCredencial credencial,
            String senha,
            Instant agora
    ) {

        if (!passwordEncoder.matches(
                senha,
                credencial.getSenhaHash()
        )) {
            registrarFalha(credencial, agora);
        }
    }

    private void registrarFalha(
            UsuarioCredencial credencial,
            Instant agora
    ) {

        credencial.registrarFalha(
                maxTentativas,
                agora,
                bloqueio
        );

        throw new CredenciaisInvalidasException(
                "Senha ou código de autenticação inválido."
        );
    }

    private void conferirBloqueio(
            UsuarioCredencial credencial,
            Instant agora
    ) {

        if (credencial.bloqueadoEm(agora)) {

            throw new ContaBloqueadaException(
                    credencial.getBloqueadoAte()
            );
        }
    }

    private UsuarioCredencial buscarCredencial(Long idUsuario) {

        return credencialService
                .buscarParaAutenticacao(idUsuario)
                .orElseThrow(() ->
                        new CredenciaisInvalidasException(
                                "Credencial indisponível."
                        )
                );
    }

    private UsuarioTotp buscarTotp(Long idUsuario) {

        return repository.findById(idUsuario)
                .orElseThrow(() ->
                        new RegraDeNegocioException(
                                "Segundo fator não configurado."
                        )
                );
    }
}