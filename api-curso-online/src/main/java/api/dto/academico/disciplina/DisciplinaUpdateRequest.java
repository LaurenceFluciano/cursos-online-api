package api.dto.academico.disciplina;

import jakarta.validation.constraints.Size;

public record DisciplinaUpdateRequest(

    @Size(min = 1)
    String nome
) {}