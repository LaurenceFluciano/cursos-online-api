package api.service.acesso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import api.dto.acesso.ChangePasswordRequest;
import api.dto.acesso.ForgotPasswordRequest;
import api.dto.acesso.LoginRequest;
import api.dto.acesso.RegisterRequest;
import api.dto.acesso.ResendVerificationRequest;
import api.dto.acesso.VerifyEmailRequest;
import api.model.acesso.OperacaoPendente;
import api.model.acesso.TipoOperacao;
import api.model.acesso.UsuarioCredencial;
import api.model.identidade.Usuario;
import api.repository.identidade.UsuarioRepository;
import api.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;

import api.service.RegraDeNegocioException;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class AuthServiceTest {

    private static final Instant AGORA = Instant.parse("2026-01-01T00:00:00Z");
    private static final String EMAIL = "pessoa@example.com";
    private static final String NOVA_SENHA = "MyNewStrongPass!2030";

    private UsuarioRepository usuarioRepository;
    private UsuarioCredencialService credencialService;
    private OperacaoPendenteService operacaoService;
    private AvisoSegurancaService avisoService;
    private EnviarCodigoAcessoService emailService;
    private RecuperacaoSenhaLimiteService limiteService;
    private PasswordEncoder passwordEncoder;
    private TokenService tokenService;
    private TotpService totpService;
    private Usuario usuario;
    private AuthService authService;
    

    @BeforeEach
    void configurar() {
        usuarioRepository = mock(UsuarioRepository.class);
        credencialService = mock(UsuarioCredencialService.class);
        operacaoService = mock(OperacaoPendenteService.class);
        avisoService = mock(AvisoSegurancaService.class);
        emailService = mock(EnviarCodigoAcessoService.class);
        limiteService = mock(RecuperacaoSenhaLimiteService.class);
        passwordEncoder = mock(PasswordEncoder.class);
        tokenService = mock(TokenService.class);
        totpService = mock(TotpService.class);

        usuario = mock(Usuario.class);

        when(usuario.getId()).thenReturn(7L);
        when(usuario.getEmail()).thenReturn(EMAIL);

        when(passwordEncoder.encode(anyString()))
                .thenAnswer(chamada -> "hash:" + chamada.getArgument(0));

        authService = new AuthService(
                usuarioRepository,
                credencialService,
                operacaoService,
                avisoService,
                emailService,
                limiteService,
                passwordEncoder,
                tokenService,
                Clock.fixed(AGORA, ZoneOffset.UTC),
                5,
                Duration.ofMinutes(15),
                5,
                Duration.ofMinutes(15),
                5,
                Duration.ofHours(24),
                Duration.ofMinutes(1),
                totpService
        );
    }

    @Test
    void solicitacaoDeRecuperacaoNormalizaEmailEUsaSomenteOperacaoDeRecuperacao() {
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.of(usuario));
        when(credencialService.existe(7L)).thenReturn(true);
        when(limiteService.registrarEnvioSePermitido(eq(EMAIL), eq(7L), any()))
                .thenReturn(true);
        when(operacaoService.buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.RECUPERACAO_SENHA
        )).thenReturn(Optional.empty());

        authService.forgotPassword(new ForgotPasswordRequest("  PESSOA@EXAMPLE.COM "));

        verify(operacaoService).cadastrarOuAtualizarCodigoSemLimite(
                eq(usuario),
                eq(TipoOperacao.RECUPERACAO_SENHA),
                eq(null),
                anyString(),
                eq(AGORA.plus(Duration.ofMinutes(15))),
                eq(AGORA)
        );
        verify(emailService).enviarCodigoRecuperacao(eq(EMAIL), anyString());
    }

    @Test
    void contaInexistenteRecebeRespostaGenericaSemEnviarEmail() {
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.empty());

        authService.forgotPassword(new ForgotPasswordRequest(EMAIL));

        verifyNoInteractions(limiteService, emailService);
    }

    @Test
    void cadastroCriaSomenteOperacaoDeCriacaoDeConta() {
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.of(usuario));
        when(credencialService.existe(7L)).thenReturn(false);
        when(operacaoService.buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.CRIACAO_CONTA
        )).thenReturn(Optional.empty());
        when(operacaoService.cadastrarOuAtualizarCodigo(
                eq(usuario),
                eq(TipoOperacao.CRIACAO_CONTA),
                anyString(),
                anyString(),
                any(Instant.class),
                any(Instant.class),
                eq(5),
                eq(Duration.ofHours(24)),
                eq(Duration.ofMinutes(1))
        )).thenReturn(true);

        authService.requisitarCriacaoConta(new RegisterRequest(
                "Pessoa",
                EMAIL,
                "CadastroSeguro2030!"
        ));

        verify(emailService).enviar(eq(EMAIL), anyString());
        verifyNoInteractions(limiteService);
    }

    @Test
    void ativacaoValidaApenasOperacaoDeCriacaoEAtivaConta() {
        String senhaCadastro = "CadastroSeguro2030!";
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.of(usuario));
        when(credencialService.existe(7L)).thenReturn(false);
        OperacaoPendente operacao = new OperacaoPendente(
                usuario,
                TipoOperacao.CRIACAO_CONTA,
                "hash:" + senhaCadastro,
                "hash:123456",
                AGORA.plusSeconds(60)
        );
        when(operacaoService.buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.CRIACAO_CONTA
        )).thenReturn(Optional.of(operacao));
        when(passwordEncoder.matches("123456", "hash:123456"))
                .thenReturn(true);
        when(passwordEncoder.matches(
                senhaCadastro,
                "hash:" + senhaCadastro
        )).thenReturn(true);
        doAnswer(chamada -> {
            ((OperacaoPendente) chamada.getArgument(0))
                    .concluir((Instant) chamada.getArgument(1));
            return null;
        }).when(operacaoService).concluir(eq(operacao), any(Instant.class));

        authService.verifyEmail(new VerifyEmailRequest(
                EMAIL,
                "123456",
                senhaCadastro
        ));

        verify(credencialService).salvar(any(UsuarioCredencial.class));
        verify(operacaoService).buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.CRIACAO_CONTA
        );
        assertNull(operacao.getCodigoHash());
    }

    @Test
    void reenvioPermaneceRestritoAoCadastro() {
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.of(usuario));
        when(credencialService.existe(7L)).thenReturn(false);
        when(operacaoService.existe(7L, TipoOperacao.CRIACAO_CONTA))
                .thenReturn(true);
        when(operacaoService.buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.CRIACAO_CONTA
        )).thenReturn(Optional.empty());
        when(operacaoService.cadastrarOuAtualizarCodigo(
                eq(usuario),
                eq(TipoOperacao.CRIACAO_CONTA),
                eq(null),
                anyString(),
                any(Instant.class),
                any(Instant.class),
                eq(5),
                eq(Duration.ofHours(24)),
                eq(Duration.ofMinutes(1))
        )).thenReturn(true);

        authService.resendVerification(new ResendVerificationRequest(EMAIL));

        verify(emailService).enviar(eq(EMAIL), anyString());
        verifyNoInteractions(limiteService);
    }

    @Test
    void codigoDeRecuperacaoAlteraSenhaLimpaBloqueioEConcluiOperacao() {
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.of(usuario));
        UsuarioCredencial credencial = new UsuarioCredencial(usuario, "senha-antiga");
        credencial.registrarFalha(5, AGORA, Duration.ofMinutes(15));
        when(credencialService.buscarParaAutenticacao(7L))
                .thenReturn(Optional.of(credencial));
        OperacaoPendente operacao = operacaoRecuperacao("hash:123456", AGORA.plusSeconds(60));
        when(operacaoService.buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.RECUPERACAO_SENHA
        )).thenReturn(Optional.of(operacao));
        when(passwordEncoder.matches("123456", "hash:123456")).thenReturn(true);
        doAnswer(chamada -> {
            ((OperacaoPendente) chamada.getArgument(0))
                    .concluir((Instant) chamada.getArgument(1));
            return null;
        }).when(operacaoService).concluir(eq(operacao), any(Instant.class));

        authService.changePassword(new ChangePasswordRequest(
                EMAIL,
                "123456",
                NOVA_SENHA
        ));

        assertEquals("hash:" + NOVA_SENHA, credencial.getSenhaHash());
        assertEquals(0, credencial.getTentativasFalhas());
        assertNull(credencial.getBloqueadoAte());
        assertEquals(1, credencial.getVersaoToken());
        assertNull(operacao.getCodigoHash());
        verify(emailService).enviarAvisoSenhaAlterada(EMAIL);
    }

    @Test
    void codigoDeCriacaoDeContaNaoPodeSerUsadoNaRecuperacao() {
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.of(usuario));
        when(credencialService.buscarParaAutenticacao(7L))
                .thenReturn(Optional.of(new UsuarioCredencial(usuario, "senha")));
        when(operacaoService.buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.RECUPERACAO_SENHA
        )).thenReturn(Optional.empty());

        assertThrows(
                VerificacaoOperacaoInvalidaException.class,
                () -> authService.changePassword(new ChangePasswordRequest(
                        EMAIL,
                        "123456",
                        NOVA_SENHA
                ))
        );
        verify(operacaoService, never()).concluir(any(), any());
    }

    @Test
    void terceiraTentativaIncorretaInvalidaCodigo() {
        when(usuarioRepository.buscarPorEmailParaAtualizacao(EMAIL))
                .thenReturn(Optional.of(usuario));
        when(credencialService.buscarParaAutenticacao(7L))
                .thenReturn(Optional.of(new UsuarioCredencial(usuario, "senha")));
        OperacaoPendente operacao = operacaoRecuperacao("hash:codigo-correto", AGORA.plusSeconds(60));
        when(operacaoService.buscarAtivaPorUsuarioId(
                7L,
                TipoOperacao.RECUPERACAO_SENHA
        )).thenReturn(Optional.of(operacao));
        when(passwordEncoder.matches("111111", "hash:codigo-correto"))
                .thenReturn(false);
        doAnswer(chamada -> {
            ((OperacaoPendente) chamada.getArgument(0))
                    .concluir((Instant) chamada.getArgument(1));
            return null;
        }).when(operacaoService).concluir(eq(operacao), any(Instant.class));

        for (int tentativa = 0; tentativa < 3; tentativa++) {
            assertThrows(
                    VerificacaoOperacaoInvalidaException.class,
                    () -> authService.changePassword(new ChangePasswordRequest(
                            EMAIL,
                            "111111",
                            NOVA_SENHA
                    ))
            );
        }

        assertEquals(3, operacao.getTentativas());
        assertNull(operacao.getCodigoHash());
        verify(operacaoService, times(1)).concluir(eq(operacao), any(Instant.class));
        verify(credencialService, never()).salvar(any());
    }

    @Test
    void loginValidoContinuaGerandoTokenComVersaoDaCredencial() {

        when(usuarioRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(usuario));

        when(usuario.getPapeis())
                .thenReturn(java.util.Set.of());

        UsuarioCredencial credencial =
                new UsuarioCredencial(usuario, "hash:senha");

        when(credencialService.buscarParaAutenticacao(7L))
                .thenReturn(Optional.of(credencial));

        when(passwordEncoder.matches("senha-correta", "hash:senha"))
                .thenReturn(true);

        when(totpService.estaAtivo(7L))
                .thenReturn(false);

        Jwt token = Jwt.withTokenValue("jwt")
                .header("alg", "HS256")
                .subject("7")
                .issuedAt(AGORA)
                .expiresAt(AGORA.plusSeconds(1800))
                .build();

        when(tokenService.gerarAcesso(usuario, 0))
                .thenReturn(token);

        authService.login(
                new LoginRequest(EMAIL, "senha-correta")
    );

    verify(totpService).estaAtivo(7L);
    verify(tokenService).gerarAcesso(usuario, 0);

    assertEquals(0, credencial.getTentativasFalhas());
    }

    @Test
    void senhaForaDaPoliticaNaoConsomeTentativa() {
        assertThrows(
                RegraDeNegocioException.class,
                () -> authService.changePassword(new ChangePasswordRequest(
                        EMAIL,
                        "123456",
                        "senha-curta"
                ))
        );
        verifyNoInteractions(usuarioRepository, operacaoService);
    }

    private OperacaoPendente operacaoRecuperacao(String hash, Instant expiraEm) {
        return new OperacaoPendente(
                usuario,
                TipoOperacao.RECUPERACAO_SENHA,
                null,
                hash,
                expiraEm
        );
    }
}
