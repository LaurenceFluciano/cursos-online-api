package api.dto.identidade;

import api.model.acesso.Papel;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

@Schema(description = "Dados cadastrais de um usuário")
public record UsuarioResponse(

    @Schema(
        description = "Identificador do usuário",
        example = "1"
    )
    Long id,

    @Schema(
        description = "Nome completo do usuário",
        example = "João da Silva"
    )
    String nome,

    @Schema(
        description = "Endereço de e-mail",
        example = "joao@email.com"
    )
    String email,

    @Schema(
        description = "Papéis atribuídos ao usuário",
        example = "[\"ALUNO\"]"
    )
    Set<Papel> papeis,

    @Schema(
        description = "Indica se o usuário possui acesso ativado à plataforma",
        example = "true"
    )
    boolean acessoAtivo

) {}