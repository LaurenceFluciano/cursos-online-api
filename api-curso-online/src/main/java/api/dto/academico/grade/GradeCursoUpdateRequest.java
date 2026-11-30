package api.dto.academico.grade;

import jakarta.validation.constraints.*;

public record GradeCursoUpdateRequest(

    @Positive
    Long disciplinaId,

    @Positive
    Integer fase,

    @Positive
    Integer cargaHoraria

) {}