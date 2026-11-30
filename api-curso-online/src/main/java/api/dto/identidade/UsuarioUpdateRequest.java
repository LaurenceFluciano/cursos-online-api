package api.dto.identidade;

import api.model.acesso.Papel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.Set;

@Schema(description = "Dados para atualização administrativa de um usuário")
public record UsuarioUpdateRequest(

    @Size(min = 1)
    @Schema(
        description = "Novo nome completo do usuário",
        example = "João Pedro da Silva"
    )
    String nome,

    @Email
    @Size(min = 1)
    @Schema(
        description = "Novo endereço de e-mail",
        example = "joaopedro@email.com"
    )
    String email,

    @Size(min = 1)
    @Schema(
        description = "Novo conjunto de papéis do usuário. Substitui os papéis anteriores",
        example = "[\"PROFESSOR\"]"
    )
    Set<@NotNull Papel> papeis

) {}