package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Credenciais para autenticação na plataforma")
public record LoginRequest(

    @NotBlank
    @Email
    @Schema(
        description = "E-mail do usuário",
        example = "joao@email.com"
    )
    String email,

    @NotBlank
    @Schema(
        description = "Senha de acesso",
        example = "MinhaSenha123!",
        format = "password",
        accessMode = Schema.AccessMode.WRITE_ONLY
    )
    String senha

) {}