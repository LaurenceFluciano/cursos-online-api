package api.dto.academico.matricula;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record MatriculaRequest(

        @NotBlank
        @Size(max = 255)
        String numero,

        @NotNull
        @Positive
        Long alunoId,

        @NotNull
        LocalDate dataMatricula

) {}