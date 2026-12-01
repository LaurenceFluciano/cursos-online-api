package api.service.acesso;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import api.dto.acesso.LoginRequest;
import api.dto.acesso.LoginResponse;
import api.dto.acesso.LoginSegundoFatorRequest;
import api.dto.acesso.MensagemResponse;
import api.dto.acesso.RegisterRequest;
import api.dto.acesso.ResendVerificationRequest;
import api.dto.acesso.VerifyEmailRequest;
import api.dto.acesso.ForgotPasswordRequest;
import api.dto.acesso.ChangePasswordRequest;
import api.mapper.acesso.AuthMapper;
import api.mapper.acesso.UsuarioCredencialMapper;
import api.model.acesso.OperacaoPendente;
import api.model.acesso.TipoOperacao;
import api.model.acesso.UsuarioCredencial;
import api.model.identidade.Usuario;
import api.repository.identidade.UsuarioRepository;
import api.security.ContaBloqueadaException;
import api.security.CredenciaisInvalidasException;
import api.security.TokenService;
import api.service.RegraDeNegocioException;

@Service
public class AuthService {

        private static final Logger log = LoggerFactory.getLogger(AuthService.class);
        private static final SecureRandom RANDOM = new SecureRandom();

        private static final Duration TEMPO_EXPIRACAO =
                Duration.ofMinutes(15);

        private static final Set<String> SENHAS_COMUNS = Set.of(
                "12345678",
                "123456789",
                "1234567890",
                "123456789012",
                "87654321",
                "11111111",
                "00000000",
                "password",
                "password1",
                "password123",
                "password123!",
                "senha123",
                "senha1234",
                "senha12345678",
                "qwerty123",
                "qwertyuiop",
                "qwerty123456",
                "abc12345",
                "iloveyou",
                "admin123",
                "admin123456!",
                "mudar123",
                "brasil123",
                "satc2026"
        );

        private final UsuarioRepository usuarioRepository;
        private final UsuarioCredencialService credencialService;
        private final OperacaoPendenteService operacaoPendenteService;
        private final AvisoSegurancaService avisoSegurancaService;
        private final EnviarCodigoAcessoService enviarCodigoAcessoService;
        private final RecuperacaoSenhaLimiteService recuperacaoSenhaLimiteService;
        private final PasswordEncoder passwordEncoder;
        private final TokenService tokenService;
        private final Clock relogio;
        private final int maxTentativas;
        private final Duration bloqueio;
        private final String hashFalso;
        private final int maxTentativasOperacao;
        private final Duration janelaTentativasOperacao;
        private final int maxEnviosCodigo;
        private final Duration janelaEnviosCodigo;
        private final Duration intervaloMinimoEnvioCodigo;

        private final TotpService totpService;

        public AuthService(
                UsuarioRepository usuarioRepository,
                UsuarioCredencialService credencialService,
                OperacaoPendenteService operacaoPendenteService,
                AvisoSegurancaService avisoSegurancaService,
                EnviarCodigoAcessoService enviarCodigoAcessoService,
                RecuperacaoSenhaLimiteService recuperacaoSenhaLimiteService,
                PasswordEncoder passwordEncoder,
                TokenService tokenService,
                Clock relogio,

                @Value("${seguranca.login.max-tentativas:5}")
                int maxTentativas,

                @Value("${seguranca.login.bloqueio:15m}")
                Duration bloqueio,

                @Value("${seguranca.operacao.max-tentativas:5}")
                int maxTentativasOperacao,

                @Value("${seguranca.operacao.janela-tentativas:15m}")
                Duration janelaTentativasOperacao,

                @Value("${seguranca.operacao.max-envios:5}")
                int maxEnviosCodigo,

                @Value("${seguranca.operacao.janela-envios:24h}")
                Duration janelaEnviosCodigo,

                @Value("${seguranca.operacao.intervalo-minimo-envio:1m}")
                Duration intervaloMinimoEnvioCodigo,
                TotpService totpService
        ) {
                this.usuarioRepository = usuarioRepository;
                this.credencialService = credencialService;
                this.operacaoPendenteService = operacaoPendenteService;
                this.avisoSegurancaService = avisoSegurancaService;
                this.enviarCodigoAcessoService = enviarCodigoAcessoService;
                this.recuperacaoSenhaLimiteService = recuperacaoSenhaLimiteService;
                this.passwordEncoder = passwordEncoder;

                this.tokenService = tokenService;
                this.relogio = relogio;

                this.maxTentativas = maxTentativas;
                this.bloqueio = bloqueio;
                this.maxTentativasOperacao = maxTentativasOperacao;
                this.janelaTentativasOperacao = janelaTentativasOperacao;
                this.maxEnviosCodigo = maxEnviosCodigo;
                this.janelaEnviosCodigo = janelaEnviosCodigo;
                this.intervaloMinimoEnvioCodigo =
                        intervaloMinimoEnvioCodigo;

                this.hashFalso = passwordEncoder.encode(
                        "senha-que-nao-existe"
                );

                this.totpService = totpService;
        }

        @Transactional
        public MensagemResponse requisitarCriacaoConta(
                RegisterRequest request
        ) {

                String email = normalizarEmail(request.email());

                MensagemResponse response = new MensagemResponse(
                        "Caso seja possível prosseguir, "
                        + "você receberá instruções por e-mail."
                );

                Usuario usuario = usuarioRepository
                        .buscarPorEmailParaAtualizacao(email)
                        .orElse(null);

                if (usuario != null && credencialService.existe(usuario.getId())) {
                        avisoSegurancaService.enviarSePermitido(usuario);
                        return response;
                }

                validarSenha(request.senha(), email);

                if (usuario == null) {
                        usuarioRepository.inserirSeNaoExistir(
                                request.nome().trim(),
                                email
                        );
                        usuario = usuarioRepository
                                .buscarPorEmailParaAtualizacao(email)
                                .orElseThrow(() -> new IllegalStateException(
                                        "Usuario inserido nao foi encontrado."
                                ));
                }

                if (credencialService.existe(usuario.getId())) {
                        avisoSegurancaService.enviarSePermitido(usuario);
                        return response;
                }

                String codigoAnterior = operacaoPendenteService
                        .buscarAtivaPorUsuarioId(
                                usuario.getId(),
                                TipoOperacao.CRIACAO_CONTA
                        )
                        .map(OperacaoPendente::getCodigoHash)
                        .orElse(null);
                String codigo = gerarCodigoDiferente(codigoAnterior);
                String senhaHash = passwordEncoder.encode(request.senha());
                String codigoHash = passwordEncoder.encode(codigo);
                Instant agora = relogio.instant();
                Instant expiraEm = agora.plus(TEMPO_EXPIRACAO);

                boolean enviado = operacaoPendenteService
                        .cadastrarOuAtualizarCodigo(
                        usuario,
                        TipoOperacao.CRIACAO_CONTA,
                        senhaHash,
                        codigoHash,
                        expiraEm,
                        agora,
                        maxEnviosCodigo,
                        janelaEnviosCodigo,
                        intervaloMinimoEnvioCodigo
                );

                if (enviado) {
                        enviarCodigoAcessoService.enviar(
                                usuario.getEmail(),
                                codigo
                        );
                }

                return response;
        }



        @Transactional(
                noRollbackFor = {
                        VerificacaoOperacaoInvalidaException.class,
                        LimiteTentativasOperacaoException.class
                }
        )
        public MensagemResponse verifyEmail(VerifyEmailRequest request) {

                String email = normalizarEmail(request.email());

                Usuario usuario = usuarioRepository
                        .buscarPorEmailParaAtualizacao(email)
                        .orElseThrow(VerificacaoOperacaoInvalidaException::new);

                if (credencialService.existe(usuario.getId())) {
                        throw new VerificacaoOperacaoInvalidaException();
                }

                OperacaoPendente operacao = operacaoPendenteService
                        .buscarAtivaPorUsuarioId(
                                usuario.getId(),
                                TipoOperacao.CRIACAO_CONTA
                        )
                        .orElseThrow(VerificacaoOperacaoInvalidaException::new);

                Instant agora = relogio.instant();

                if (!operacao.prepararTentativa(
                        agora,
                        janelaTentativasOperacao,
                        maxTentativasOperacao
                )) {
                        throw new LimiteTentativasOperacaoException(
                                operacao.getTentativasDesde()
                                        .plus(janelaTentativasOperacao)
                        );
                }

                if (!codigoValido(operacao, request, agora)) {
                        operacao.registrarFalhaVerificacao();
                        operacaoPendenteService.salvar(operacao);
                        throw new VerificacaoOperacaoInvalidaException();
                }

                criarConta(operacao, agora);

                return new MensagemResponse("Conta criada com sucesso.");
        }


        private void criarConta(OperacaoPendente operacao, Instant agora) {

                credencialService.salvar(
                        UsuarioCredencialMapper.toEntity(operacao)
                );

                operacaoPendenteService.concluir(operacao, agora);
        }


        private boolean codigoValido(
                OperacaoPendente operacao,
                VerifyEmailRequest request,
                Instant agora
        ) {
                if (operacao.getCodigoHash() == null
                        || !agora.isBefore(operacao.getExpiraEm())) {
                        return false;
                }

                if (!passwordEncoder.matches(
                                request.codigo(),
                                operacao.getCodigoHash()
                )) {
                        return false;
                }

                return operacao.getSenhaHash() != null
                        && passwordEncoder.matches(
                                request.senha(),
                                operacao.getSenhaHash()
                        );
        }

        @Transactional
        public MensagemResponse resendVerification(
                ResendVerificationRequest request
        ) {
                String email = normalizarEmail(request.email());

                MensagemResponse response = new MensagemResponse(
                        "Caso seja possível prosseguir, "
                        + "você receberá instruções por e-mail."
                );

                Usuario usuario = usuarioRepository
                        .buscarPorEmailParaAtualizacao(email)
                        .orElse(null);

                if (usuario == null) {
                        return response;
                }

                if (credencialService.existe(usuario.getId())) {
                        avisoSegurancaService.enviarSePermitido(usuario);
                        return response;
                }

                if (!operacaoPendenteService.existe(
                        usuario.getId(),
                        TipoOperacao.CRIACAO_CONTA
                )) {
                        return response;
                }

                String codigoAnterior = operacaoPendenteService
                        .buscarAtivaPorUsuarioId(
                                usuario.getId(),
                                TipoOperacao.CRIACAO_CONTA
                        )
                        .map(OperacaoPendente::getCodigoHash)
                        .orElse(null);
                String codigo = gerarCodigoDiferente(codigoAnterior);
                String codigoHash = passwordEncoder.encode(codigo);
                Instant agora = relogio.instant();
                Instant expiraEm = agora.plus(TEMPO_EXPIRACAO);

                boolean enviado = operacaoPendenteService
                        .cadastrarOuAtualizarCodigo(
                        usuario,
                        TipoOperacao.CRIACAO_CONTA,
                        null,
                        codigoHash,
                        expiraEm,
                        agora,
                        maxEnviosCodigo,
                        janelaEnviosCodigo,
                        intervaloMinimoEnvioCodigo
                );

                if (enviado) {
                        enviarCodigoAcessoService.enviar(
                                usuario.getEmail(),
                                codigo
                        );
                }

                return response;
        }

        @Transactional
        public MensagemResponse forgotPassword(ForgotPasswordRequest request) {
                String email = normalizarEmail(request.email());
                MensagemResponse response = new MensagemResponse(
                        "Caso seja possível prosseguir, você receberá instruções por e-mail."
                );

                Usuario usuario = usuarioRepository
                        .buscarPorEmailParaAtualizacao(email)
                        .orElse(null);
                if (usuario == null || !credencialService.existe(usuario.getId())) {
                        return response;
                }

                Instant agora = relogio.instant();
                if (!recuperacaoSenhaLimiteService.registrarEnvioSePermitido(
                        email,
                        usuario.getId(),
                        agora
                )) {
                        return response;
                }

                String codigoAnterior = operacaoPendenteService
                        .buscarAtivaPorUsuarioId(
                                usuario.getId(),
                                TipoOperacao.RECUPERACAO_SENHA
                        )
                        .map(OperacaoPendente::getCodigoHash)
                        .orElse(null);
                String codigo = gerarCodigoDiferente(codigoAnterior);
                String codigoHash = passwordEncoder.encode(codigo);
                Instant expiraEm = agora.plus(TEMPO_EXPIRACAO);

                operacaoPendenteService.cadastrarOuAtualizarCodigoSemLimite(
                        usuario,
                        TipoOperacao.RECUPERACAO_SENHA,
                        null,
                        codigoHash,
                        expiraEm,
                        agora
                );
                enviarEmailComSeguranca(
                        () -> enviarCodigoAcessoService
                                .enviarCodigoRecuperacao(usuario.getEmail(), codigo)
                );
                return response;
        }

        @Transactional(noRollbackFor = VerificacaoOperacaoInvalidaException.class)
        public void changePassword(ChangePasswordRequest request) {
                String email = normalizarEmail(request.email());
                validarSenha(request.novaSenha(), email);

                Usuario usuario = usuarioRepository
                        .buscarPorEmailParaAtualizacao(email)
                        .orElseThrow(VerificacaoOperacaoInvalidaException::new);
                UsuarioCredencial credencial = credencialService
                        .buscarParaAutenticacao(usuario.getId())
                        .orElseThrow(VerificacaoOperacaoInvalidaException::new);
                OperacaoPendente operacao = operacaoPendenteService
                        .buscarAtivaPorUsuarioId(
                                usuario.getId(),
                                TipoOperacao.RECUPERACAO_SENHA
                        )
                        .orElseThrow(VerificacaoOperacaoInvalidaException::new);

                Instant agora = relogio.instant();
                if (operacao.getCodigoHash() == null
                        || !agora.isBefore(operacao.getExpiraEm())) {
                        operacaoPendenteService.concluir(operacao, agora);
                        throw new VerificacaoOperacaoInvalidaException();
                }

                if (!passwordEncoder.matches(
                        request.codigo(),
                        operacao.getCodigoHash()
                )) {
                        operacao.registrarFalhaVerificacao();
                        if (operacao.getTentativas() >= 3) {
                                operacaoPendenteService.concluir(operacao, agora);
                        } else {
                                operacaoPendenteService.salvar(operacao);
                        }
                        throw new VerificacaoOperacaoInvalidaException();
                }

                credencial.alterarSenha(passwordEncoder.encode(request.novaSenha()));
                credencialService.salvar(credencial);
                operacaoPendenteService.concluir(operacao, agora);
                enviarEmailComSeguranca(
                        () -> enviarCodigoAcessoService
                                .enviarAvisoSenhaAlterada(usuario.getEmail())
                );
        }

        @Transactional(
                noRollbackFor = {
                        CredenciaisInvalidasException.class,
                        ContaBloqueadaException.class
                }
        )
        public LoginResponse login(LoginRequest request) {
                String email = normalizarEmail(request.email());

                Instant agora = relogio.instant();

                Usuario usuario = usuarioRepository
                        .findByEmail(email)
                        .orElse(null);

                if (usuario == null) {

                        passwordEncoder.matches(
                                request.senha(),
                                hashFalso
                        );

                        throw credenciaisInvalidas();
                }

                UsuarioCredencial credencial = credencialService
                        .buscarParaAutenticacao(usuario.getId())
                        .orElse(null);

                if (credencial == null) {

                        passwordEncoder.matches(
                                request.senha(),
                                hashFalso
                        );

                        throw credenciaisInvalidas();
                }

                conferirBloqueio(credencial, agora);

                if (!passwordEncoder.matches(
                        request.senha(),
                        credencial.getSenhaHash()
                )) {

                        credencial.registrarFalha(
                                maxTentativas,
                                agora,
                                bloqueio
                        );

                        throw credenciaisInvalidas();
                }

                if (totpService.estaAtivo(usuario.getId())) {
                        Jwt desafio = tokenService.gerarDesafio(
                                usuario,
                                credencial.getVersaoToken()
                        );

                        return AuthMapper.toResponsePendente(
                                desafio.getTokenValue(),
                                Duration.between(
                                        desafio.getIssuedAt(),
                                        desafio.getExpiresAt()
                                ).toSeconds()
                        );
                }

                return concluirLogin(usuario, credencial);
        }

        @Transactional(
                noRollbackFor = {
                        CredenciaisInvalidasException.class,
                        ContaBloqueadaException.class
                }
        )
        public LoginResponse confirmarSegundoFator(
                        LoginSegundoFatorRequest request
                ) {

                Instant agora = relogio.instant();

                Long idUsuario = tokenService.lerDesafio(
                        request.desafio()
                );

                UsuarioCredencial credencial = credencialService
                        .buscarParaAutenticacao(idUsuario)
                        .orElseThrow(this::credenciaisInvalidas);

                conferirBloqueio(credencial, agora);

                if (!totpService.validarSegundoFator(
                        idUsuario,
                        request.codigo(),
                        agora
                )) {

                        credencial.registrarFalha(
                                maxTentativas,
                                agora,
                                bloqueio
                        );

                        throw new CredenciaisInvalidasException(
                                "Código de autenticação inválido ou já utilizado."
                        );
                }

                return concluirLogin(
                        credencial.getUsuario(),
                        credencial
                );
        }

        // Métodos auxiliares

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

        private LoginResponse concluirLogin(
                Usuario usuario,
                UsuarioCredencial credencial
        ) {

                        credencial.registrarSucesso();

                        Jwt token = tokenService.gerarAcesso(
                                usuario,
                                credencial.getVersaoToken()
                        );

                        long expiresIn = Duration.between(
                                token.getIssuedAt(),
                                token.getExpiresAt()
                        ).toSeconds();

                        return AuthMapper.toResponse(
                                token.getTokenValue(),
                                expiresIn
                        );
        }

        private CredenciaisInvalidasException credenciaisInvalidas() {
                return new CredenciaisInvalidasException(
                        "E-mail ou senha inválidos."
                );
        }

        private void enviarEmailComSeguranca(Runnable envio) {
                try {
                        envio.run();
                } catch (RuntimeException erro) {
                        log.warn("Falha ao enviar e-mail de segurança.", erro);
                }
        }

        private String gerarCodigo() {
                return String.format(
                        Locale.ROOT,
                        "%06d",
                        RANDOM.nextInt(1_000_000)
                );
        }

        private String gerarCodigoDiferente(String codigoHashAnterior) {
                String codigo;
                do {
                        codigo = gerarCodigo();
                } while (codigoHashAnterior != null
                        && passwordEncoder.matches(
                                codigo,
                                codigoHashAnterior
                        ));
                return codigo;
        }

        private static String normalizarEmail(String email) {
                return email.trim().toLowerCase(Locale.ROOT);
        }

        private void validarSenha(String senha, String email) {

                if (senha.length() < 12) {
                throw new RegraDeNegocioException(
                        "A senha deve possuir pelo menos 12 caracteres."
                );
                }

                if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new RegraDeNegocioException(
                        "A senha não pode ultrapassar 72 bytes."
                );
                }

                String minuscula = senha.toLowerCase(Locale.ROOT);

                if (SENHAS_COMUNS.contains(minuscula)) {
                throw new RegraDeNegocioException(
                        "Esta senha é muito comum. Escolha outra."
                );
                }

                String antesDaArroba = email.substring(
                        0,
                        email.indexOf('@')
                );

                if (minuscula.contains(email)
                        || (antesDaArroba.length() >= 4
                        && minuscula.contains(antesDaArroba))) {

                throw new RegraDeNegocioException(
                        "A senha não pode conter informações do seu e-mail."
                );
                }

                if (senha.codePoints().distinct().count() == 1) {
                throw new RegraDeNegocioException(
                        "A senha não pode ser composta por um único "
                        + "caractere repetido."
                );
                }
        }
}
