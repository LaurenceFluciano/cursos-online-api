package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "E-mail da conta para recuperação de senha")
public record ForgotPasswordRequest(

    @NotBlank
    @Email
    @Size(max = 255)
    @Schema(description = "Endereço de e-mail cadastrado", example = "joao@email.com")
    String email

) {
    public ForgotPasswordRequest {
        if (email != null) {
            email = email.trim();
        }
    }
}
