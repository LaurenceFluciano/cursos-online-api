package api.controller.acesso;

import api.dto.acesso.*;
import api.service.acesso.AuthService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(
    name = "Autenticação",
    description = "Ativação de acesso e autenticação na plataforma"
)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(
        summary = "Requisitar criação de conta",
        description = """
            Solicita a criação ou ativação de uma conta. A resposta é genérica
            e aceita para não revelar se o endereço já possui acesso ativo.
            O código só é enviado quando os limites de segurança permitem.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "202",
            description = "Solicitação recebida"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos ou senha insegura"
        )
    })
    public ResponseEntity<MensagemResponse> requisitarCriacaoConta(
            @RequestBody @Valid RegisterRequest request
    ) {
        return ResponseEntity
                .accepted()
                .body(authService.requisitarCriacaoConta(request));
    }

    @PostMapping("/verify-email")
    @Operation(
        summary = "Verificar e-mail",
        description = "Valida o código de verificação e ativa "
            + "o acesso associado à solicitação de registro."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Acesso ativado"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Solicitação ou código inválido"
        ),
        @ApiResponse(
            responseCode = "429",
            description = "Limite de tentativas excedido"
        )
    })
    public ResponseEntity<MensagemResponse> verifyEmail(
            @RequestBody @Valid VerifyEmailRequest request
    ) {
        return ResponseEntity.ok(
                authService.verifyEmail(request)
        );
    }

    @PostMapping("/resend-verification")
    @Operation(
        summary = "Reenviar código de verificação",
        description = """
            Solicita o reenvio do código. A resposta é genérica e aceita;
            envios acima dos limites são suprimidos sem invalidar um código
            que ainda esteja válido.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "202",
            description = "Solicitação recebida"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos"
        )
    })
    public ResponseEntity<MensagemResponse> resendVerification(
            @RequestBody @Valid ResendVerificationRequest request
    ) {
        return ResponseEntity
                .accepted()
                .body(authService.resendVerification(request));
    }

    @PostMapping("/forgot-password")
    @Operation(
        summary = "Solicitar recuperação de senha",
        description = """
            Solicita ou reenvia um código temporário de recuperação. A resposta
            é sempre genérica e aceita, sem revelar se a conta existe.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "202", description = "Solicitação recebida"),
        @ApiResponse(responseCode = "400", description = "E-mail inválido")
    })
    public ResponseEntity<MensagemResponse> forgotPassword(
            @RequestBody @Valid ForgotPasswordRequest request
    ) {
        return ResponseEntity.accepted().body(authService.forgotPassword(request));
    }

    @PostMapping("/change-password")
    @Operation(
        summary = "Redefinir senha",
        description = """
            Valida um código de recuperação de senha, aplica a política de
            segurança e invalida os tokens de acesso anteriores.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Senha alterada"),
        @ApiResponse(responseCode = "400", description = "Código inválido ou senha insegura")
    })
    public ResponseEntity<Void> changePassword(
            @RequestBody @Valid ChangePasswordRequest request
    ) {
        authService.changePassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    @Operation(
        summary = "Autenticar usuário",
        description = """
            Valida as credenciais do usuário.

            Caso a autenticação em dois fatores esteja ativa,
            retorna um desafio temporário que deverá ser
            confirmado em POST /auth/login/2fa.

            Caso contrário, retorna diretamente o JWT de acesso.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Autenticação realizada"
        ),
        @ApiResponse(
            responseCode = "202",
            description = "Segundo fator de autenticação necessário"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Credenciais inválidas ou acesso indisponível"
        ),
        @ApiResponse(
            responseCode = "429",
            description = "Limite de tentativas excedido"
        )
    })
    public ResponseEntity<LoginResponse> login(
            @RequestBody @Valid LoginRequest request
    ) {

        LoginResponse response = authService.login(request);

        if (response.segundoFatorPendente()) {
            return ResponseEntity.accepted().body(response);
        }

        return ResponseEntity.ok(response);
    }



    @PostMapping("/login/2fa")
    @Operation(
        summary = "Confirmar segundo fator de autenticação",
        description = """
            Conclui uma autenticação pendente mediante
            a validação do desafio temporário e do código
            TOTP gerado pelo aplicativo autenticador.

            Somente após a confirmação será emitido
            o token JWT de acesso.
            """
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Autenticação concluída"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Desafio ou código inválido, expirado ou já utilizado"
        ),
        @ApiResponse(
            responseCode = "429",
            description = "Limite de tentativas excedido"
        )
    })
    public ResponseEntity<LoginResponse> confirmarSegundoFator(
            @RequestBody @Valid LoginSegundoFatorRequest request
    ) {
        return ResponseEntity.ok(
                authService.confirmarSegundoFator(request)
        );
    }
}