package api.dto.acesso;

import java.time.Instant;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Estado da autenticação em dois fatores do usuário")
public record TotpStatusResponse(

        @Schema(
                description = "Indica se o segundo fator está ativo",
                example = "true"
        )
        boolean ativo,

        @Schema(
                description = "Instante de ativação do segundo fator. Nulo quando desativado",
                example = "2026-11-30T21:30:00Z",
                nullable = true
        )
        Instant ativadoEm

) {}