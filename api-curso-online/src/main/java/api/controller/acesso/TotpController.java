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
    @Operation(summary = "Consultar status do segundo fator")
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
                Gera um segredo TOTP e um QR Code.
                O segundo fator permanece inativo até
                a confirmação de um código válido.
                """
    )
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
    @Operation(summary = "Ativar segundo fator")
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
    @Operation(summary = "Desativar segundo fator")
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