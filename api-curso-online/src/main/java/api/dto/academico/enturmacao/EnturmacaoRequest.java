package api.dto.academico.enturmacao;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EnturmacaoRequest(

        @NotNull
        @Positive
        Long matriculaId,

        @NotNull
        LocalDate dataEnturmacao

) {}