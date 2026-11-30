package api.dto.academico.matricula;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record MatriculaUpdateRequest(

        @Size(min = 1, max = 255)
        String numero,

        LocalDate dataMatricula

) {}