package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Solicitação de reenvio do código de verificação")
public record ResendVerificationRequest(

    @NotBlank
    @Email
    @Schema(
        description = "E-mail associado ao registro pendente",
        example = "joao@email.com"
    )
    String email

) {}