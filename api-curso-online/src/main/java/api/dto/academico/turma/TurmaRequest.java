package api.dto.academico.turma;

import api.model.academico.Modalidade;
import api.model.academico.EnumTipoPeriodoTurma;
import api.model.academico.EnumTurnoTurma;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record TurmaRequest(

        @NotBlank
        @Size(max = 255)
        String nome,

        @NotNull
        @Positive
        Long disciplinaId,

        @NotNull
        Modalidade modalidade,

        @NotBlank
        @Size(max = 255)
        String periodoLetivo,

        @NotNull
        EnumTipoPeriodoTurma tipoPeriodo,

        EnumTurnoTurma turno,

        @NotNull
        LocalDate dataInicio,

        @NotNull
        LocalDate dataInicioAulas,

        @NotNull
        LocalDate dataFimAulas,

        @NotNull
        LocalDate dataFim,

        @NotNull
        @Positive
        Integer cargaHoraria,

        @NotNull
        @Positive
        Integer vagas

) {}