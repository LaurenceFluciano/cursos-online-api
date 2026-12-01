package api.dto.academico.curso;

import api.model.academico.EnumUnidadeDuracao;
import jakarta.validation.constraints.*;

public record CursoUpdateRequest(

    @Size(min = 1)
    String nome,

    String descricao,

    @Size(min = 1)
    String grau,

    @Positive
    Integer duracao,

    EnumUnidadeDuracao unidadeDuracao,

    @Positive
    Integer cargaHoraria

) {}
