package api.dto.academico.disciplina;

import jakarta.validation.constraints.NotBlank;

public record DisciplinaRequest(

    @NotBlank
    String nome

) {}