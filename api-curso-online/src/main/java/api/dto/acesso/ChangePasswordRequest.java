package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Código de recuperação e nova senha")
public record ChangePasswordRequest(

    @NotBlank
    @Email
    @Size(max = 255)
    @Schema(description = "Endereço de e-mail cadastrado", example = "joao@email.com")
    String email,

    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$")
    @Schema(description = "Código de seis dígitos enviado por e-mail", example = "042817")
    String codigo,

    @NotBlank
    @Size(min = 12, max = 72)
    @Schema(
        description = "Nova senha; também deve respeitar a política de segurança",
        format = "password",
        accessMode = Schema.AccessMode.WRITE_ONLY,
        example = "MinhaSenhaSegura123!"
    )
    String novaSenha

) {
    public ChangePasswordRequest {
        if (email != null) {
            email = email.trim();
        }
    }
}
