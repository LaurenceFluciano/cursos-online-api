package api.dto.academico.curso;

import api.model.academico.EnumUnidadeDuracao;
import jakarta.validation.constraints.*;

public record CursoRequest(

    @NotBlank
    String nome,

    String descricao,

    @NotBlank
    String grau,

    @NotNull
    @Positive
    Integer duracao,

    @NotNull
    EnumUnidadeDuracao unidadeDuracao,

    @NotNull
    @Positive
    Integer cargaHoraria

) {}
