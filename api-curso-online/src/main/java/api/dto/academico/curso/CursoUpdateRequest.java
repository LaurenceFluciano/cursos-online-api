package api.dto.academico.curso;

import jakarta.validation.constraints.*;

public record CursoUpdateRequest(

    @Size(min = 1)
    String nome,

    String descricao,

    @Size(min = 1)
    String grau,

    @Positive
    Integer duracao,

    @Positive
    Integer cargaHoraria

) {}