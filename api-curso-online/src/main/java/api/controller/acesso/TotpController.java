package api.controller.acesso;

import api.dto.acesso.*;
import api.service.acesso.TotpService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/2fa")
@Tag(
        name = "Autenticação — Segundo Fator",
        description = "Gerenciamento da autenticação TOTP"
)
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(
                responseCode = "401",
                description = "Autenticação ou credenciais inválidas",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "403",
                description = "Acesso negado",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "429",
                description = "Limite de tentativas excedido",
                content = @Content
        )
})
public class TotpController {

    private final TotpService service;

    public TotpController(TotpService service) {
        this.service = service;
    }

    @GetMapping("/status")
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "Consultar status do segundo fator",
            description = """
                Retorna o estado atual da autenticação em dois fatores
                do usuário autenticado, incluindo a data de ativação,
                quando disponível.
                """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Status do segundo fator retornado",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(
                            implementation = TotpStatusResponse.class
                    )
            )
    )
    public ResponseEntity<TotpStatusResponse> consultarStatus(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return ResponseEntity.ok(
                service.consultarStatus(
                        Long.parseLong(jwt.getSubject())
                )
        );
    }

    @PostMapping("/configurar")
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "Configurar segundo fator",
            description = """
                Gera um segredo TOTP e um QR Code mediante
                a confirmação da senha atual do usuário.

                O segundo fator permanece inativo até
                a confirmação de um código válido.

                A configuração pendente possui validade
                de dez minutos.

                O segredo, a URI e o QR Code são informações
                sensíveis e não devem ser compartilhados.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Configuração do segundo fator gerada",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = TotpConfiguracaoResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou segundo fator já ativo",
                    content = @Content
            )
    })
    public ResponseEntity<TotpConfiguracaoResponse> configurar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid TotpConfigurarRequest request
    ) {

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(service.configurar(
                        Long.parseLong(jwt.getSubject()),
                        request
                ));
    }

    @PostMapping("/ativar")
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "Ativar segundo fator",
            description = """
                Confirma a configuração do segundo fator
                mediante a validação de um código TOTP.

                A configuração deverá existir, permanecer
                válida e ainda não estar ativa.

                Após a ativação, os próximos logins exigirão
                a confirmação do segundo fator.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Segundo fator ativado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = TotpStatusResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = """
                        Dados inválidos, configuração inexistente,
                        expirada ou segundo fator já ativo
                        """,
                    content = @Content
            )
    })
    public ResponseEntity<TotpStatusResponse> ativar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid TotpAtivarRequest request
    ) {

        return ResponseEntity.ok(
                service.ativar(
                        Long.parseLong(jwt.getSubject()),
                        request
                )
        );
    }

    @PostMapping("/desativar")
    @PreAuthorize("isAuthenticated()")
    @Operation(
            summary = "Desativar segundo fator",
            description = """
                Desativa a autenticação em dois fatores mediante
                a confirmação da senha atual e de um código TOTP.

                Após a desativação, os próximos logins não exigirão
                a confirmação do segundo fator TOTP.
                """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Segundo fator desativado",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou segundo fator não ativo",
                    content = @Content
            )
    })
    public ResponseEntity<Void> desativar(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody @Valid TotpDesativarRequest request
    ) {

        service.desativar(
                Long.parseLong(jwt.getSubject()),
                request
        );

        return ResponseEntity.noContent().build();
    }
}