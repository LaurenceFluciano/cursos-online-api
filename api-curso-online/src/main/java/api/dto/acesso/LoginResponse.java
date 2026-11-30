package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta de autenticação contendo o token de acesso")
public record LoginResponse(

    @Schema(
        description = "Token JWT de acesso"
    )
    String accessToken,

    @Schema(
        description = "Tipo do token de autenticação",
        example = "Bearer"
    )
    String tokenType,

    @Schema(
        description = "Tempo de validade do token em segundos",
        example = "3600"
    )
    Long expiresIn

) {}