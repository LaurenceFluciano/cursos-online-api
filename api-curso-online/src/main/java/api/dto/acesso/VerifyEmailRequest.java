package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Dados para verificação do endereço de e-mail")
public record VerifyEmailRequest(

    @NotBlank
    @Email
    @Schema(
        description = "E-mail associado à solicitação de registro",
        example = "joao@email.com"
    )
    String email,

    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$")
    @Schema(
        description = "Código de verificação de seis dígitos enviado ao e-mail",
        example = "042817"
    )
    String codigo,

    @NotBlank
    @Size(min = 8, max = 128)
    @Schema(
        description = "Senha informada na solicitação de registro",
        format = "password",
        accessMode = Schema.AccessMode.WRITE_ONLY,
        example = "MinhaSenha123!"
    )
    String senha

) {}