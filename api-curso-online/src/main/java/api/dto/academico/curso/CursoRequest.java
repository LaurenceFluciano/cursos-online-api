package api.dto.academico.curso;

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
    @Positive
    Integer cargaHoraria

) {}