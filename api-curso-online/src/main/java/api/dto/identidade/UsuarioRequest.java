package api.dto.identidade;

import api.model.acesso.Papel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.Set;

@Schema(description = "Dados para cadastro administrativo de um usuário")
public record UsuarioRequest(

    @NotBlank
    @Schema(
        description = "Nome completo do usuário",
        example = "João da Silva"
    )
    String nome,

    @NotBlank
    @Email
    @Schema(
        description = "E-mail utilizado para ativação e acesso à plataforma",
        example = "joao@email.com"
    )
    String email,

    @NotEmpty
    @Schema(
        description = "Papéis atribuídos ao usuário pela instituição",
        example = "[\"ALUNO\", \"PROFESSOR\"]"
    )
    Set<@NotNull Papel> papeis

) {}