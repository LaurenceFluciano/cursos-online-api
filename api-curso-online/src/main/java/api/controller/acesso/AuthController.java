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
            Solicita a criação ou ativação de uma conta.
            O acesso somente será concedido após a confirmação
            do código enviado ao endereço de e-mail informado.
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
        ),
        @ApiResponse(
            responseCode = "429",
            description = "Limite de solicitações excedido"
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
        description = "Solicita o reenvio do código para um registro pendente."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "202",
            description = "Solicitação recebida"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos"
        ),
        @ApiResponse(
            responseCode = "429",
            description = "Limite de solicitações excedido"
        )
    })
    public ResponseEntity<MensagemResponse> resendVerification(
            @RequestBody @Valid ResendVerificationRequest request
    ) {
        return ResponseEntity
                .accepted()
                .body(authService.resendVerification(request));
    }

    @PostMapping("/login")
    @Operation(
        summary = "Autenticar usuário",
        description = "Autentica um usuário com acesso ativo "
            + "e retorna um token JWT Bearer."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Autenticação realizada"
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
        return ResponseEntity.ok(
                authService.login(request)
        );
    }
}