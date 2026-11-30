package api.dto.academico.turma;

import jakarta.validation.constraints.*;

public record TurmaProfessorRequest(

        @NotNull
        @Positive
        Long professorId

) {}