package api.service.acesso;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;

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
import api.mapper.acesso.AuthMapper;
import api.mapper.acesso.UsuarioCredencialMapper;
import api.model.acesso.RegistroPendente;
import api.model.acesso.UsuarioCredencial;
import api.model.identidade.Usuario;
import api.repository.identidade.UsuarioRepository;
import api.security.ContaBloqueadaException;
import api.security.CredenciaisInvalidasException;
import api.security.TokenService;
import api.service.RegraDeNegocioException;

@Service
public class AuthService {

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
        private final RegistroPendenteService registroPendenteService;
        private final EnviarCodigoAcessoService enviarCodigoAcessoService;
        private final PasswordEncoder passwordEncoder;
        private final TokenService tokenService;
        private final Clock relogio;
        private final int maxTentativas;
        private final Duration bloqueio;
        private final String hashFalso;

        private final TotpService totpService;

        public AuthService(
                UsuarioRepository usuarioRepository,
                UsuarioCredencialService credencialService,
                RegistroPendenteService registroPendenteService,
                EnviarCodigoAcessoService enviarCodigoAcessoService,
                PasswordEncoder passwordEncoder,
                TokenService tokenService,
                Clock relogio,

                @Value("${seguranca.login.max-tentativas:5}")
                int maxTentativas,

                @Value("${seguranca.login.bloqueio:15m}")
                Duration bloqueio,

                TotpService totpService
        ) {
                this.usuarioRepository = usuarioRepository;
                this.credencialService = credencialService;
                this.registroPendenteService = registroPendenteService;
                this.enviarCodigoAcessoService = enviarCodigoAcessoService;
                this.passwordEncoder = passwordEncoder;

                this.tokenService = tokenService;
                this.relogio = relogio;

                this.maxTentativas = maxTentativas;
                this.bloqueio = bloqueio;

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

                validarSenha(request.senha(), email);

                MensagemResponse response = new MensagemResponse(
                        "Caso seja possível realizar o cadastro, "
                        + "um código de verificação será enviado."
                );

                Usuario usuario = usuarioRepository
                        .findByEmail(email)
                        .orElseGet(() -> usuarioRepository.save(
                                new Usuario(
                                        request.nome().trim(),
                                        email
                                )
                        ));

                if (credencialService.existe(usuario.getId())) {
                        return response;
                }

                String codigo = gerarCodigo();

                String senhaHash = passwordEncoder.encode(request.senha());

                String codigoHash = passwordEncoder.encode(codigo);

                Instant expiraEm = Instant.now().plus(TEMPO_EXPIRACAO);

                registroPendenteService.cadastrar(
                        usuario.getId(),
                        senhaHash,
                        codigoHash,
                        expiraEm
                );

                enviarCodigoAcessoService.enviar(
                        usuario.getEmail(),
                        codigo
                );

                return response;
        }


        @Transactional
        public MensagemResponse verifyEmail(VerifyEmailRequest request) {

                String email = normalizarEmail(request.email());

                Usuario usuario = usuarioRepository.findByEmail(email)
                        .orElseThrow(() -> new RegraDeNegocioException(
                                "Solicitação de cadastro inválida."
                        ));

                if (credencialService.existe(usuario.getId())) {
                        throw new RegraDeNegocioException(
                                "Solicitação de cadastro inválida."
                        );
                }

                RegistroPendente registro = registroPendenteService
                        .buscarPorId(usuario.getId());

                validarRegistroPendente(registro, request);

                criarConta(registro);

                return new MensagemResponse("Conta criada com sucesso.");
        }


        private void criarConta(RegistroPendente registro) {

                credencialService.salvar(
                        UsuarioCredencialMapper.toEntity(registro)
                );

                registroPendenteService.remover(registro.getId());
        }


        private void validarRegistroPendente(
                RegistroPendente registro,
                VerifyEmailRequest request
        ) {

                if (!Instant.now().isBefore(registro.getExpiraEm())) {
                        throw new RegraDeNegocioException(
                                "O código de verificação expirou."
                        );
                }

                if (!passwordEncoder.matches(
                        request.codigo(),
                        registro.getCodigoHash()
                )) {
                        throw new RegraDeNegocioException(
                                "Código de verificação inválido."
                        );
                }

                if (!passwordEncoder.matches(
                        request.senha(),
                        registro.getSenhaHash()
                )) {
                        throw new RegraDeNegocioException(
                                "A senha não corresponde à solicitação de cadastro."
                        );
                }
        }

        @Transactional
        public MensagemResponse resendVerification(
                ResendVerificationRequest request
        ) {
                String email = normalizarEmail(request.email());

                MensagemResponse response = new MensagemResponse(
                        "Caso exista uma solicitação pendente, "
                        + "um novo código de verificação será enviado."
                );

                Usuario usuario = usuarioRepository
                        .findByEmail(email)
                        .orElse(null);

                if (usuario == null) {
                        return response;
                }

                if (credencialService.existe(usuario.getId())) {
                        return response;
                }

                if (!registroPendenteService.existe(usuario.getId())) {
                        return response;
                }

                String codigo = gerarCodigo();

                String codigoHash = passwordEncoder.encode(codigo);

                Instant expiraEm = Instant.now().plus(TEMPO_EXPIRACAO);

                registroPendenteService.atualizar(
                        usuario.getId(),
                        codigoHash,
                        expiraEm,
                        0
                );

                enviarCodigoAcessoService.enviar(
                        usuario.getEmail(),
                        codigo
                );

                return response;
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

                Jwt desafio = tokenService.gerarDesafio(usuario);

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

        Jwt token = tokenService.gerarAcesso(usuario);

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

        private String gerarCodigo() {
                return String.format(
                        Locale.ROOT,
                        "%06d",
                        RANDOM.nextInt(1_000_000)
                );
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