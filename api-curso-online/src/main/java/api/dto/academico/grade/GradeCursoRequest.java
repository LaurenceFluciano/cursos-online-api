package api.dto.academico.grade;

import jakarta.validation.constraints.*;

public record GradeCursoRequest(

    @NotNull
    @Positive
    Long disciplinaId,

    @NotNull
    @Positive
    Integer fase,

    @NotNull
    @Positive
    Integer cargaHoraria

) {}