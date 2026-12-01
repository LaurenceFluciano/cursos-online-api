package api.dto.acesso;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Resultado do processo de autenticação")
public record LoginResponse(

        @Schema(description = "Token JWT de acesso")
        String accessToken,

        @Schema(example = "Bearer")
        String tokenType,

        @Schema(description = "Validade do token ou desafio em segundos")
        long expiresIn,

        @Schema(description = "Indica se o segundo fator é necessário")
        boolean segundoFatorPendente,

        @Schema(description = "Token temporário do desafio de autenticação")
        String desafio

) {}