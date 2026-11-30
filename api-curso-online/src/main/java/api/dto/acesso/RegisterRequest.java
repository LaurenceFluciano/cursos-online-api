package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Solicitação de criação de conta na plataforma")
public record RegisterRequest(

    @NotBlank
    @Size(max = 255)
    @Schema(
        description = "Nome completo do usuário",
        example = "João da Silva"
    )
    String nome,

    @NotBlank
    @Email
    @Size(max = 255)
    @Schema(
        description = "Endereço de e-mail",
        example = "joao@email.com"
    )
    String email,

    @NotBlank
    @Size(min = 12, max = 72)
    @Schema(
        description = """
            Senha com pelo menos 12 caracteres.
            Não pode conter senhas comuns ou informações
            facilmente associadas ao usuário.
            Limite máximo de 72 bytes em UTF-8.
            """,
        format = "password",
        accessMode = Schema.AccessMode.WRITE_ONLY
    )
    String senha

) {}