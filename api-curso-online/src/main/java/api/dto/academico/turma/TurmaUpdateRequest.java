package api.dto.academico.turma;

import api.model.academico.Modalidade;
import api.model.academico.EnumTipoPeriodoTurma;
import api.model.academico.EnumTurnoTurma;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record TurmaUpdateRequest(

        @Size(min = 1, max = 255)
        String nome,

        @Positive
        Long disciplinaId,

        Modalidade modalidade,

        @Size(min = 1, max = 255)
        String periodoLetivo,

        EnumTipoPeriodoTurma tipoPeriodo,

        EnumTurnoTurma turno,

        LocalDate dataInicio,

        LocalDate dataInicioAulas,

        LocalDate dataFimAulas,

        LocalDate dataFim,

        @Positive
        Integer cargaHoraria,

        @Positive
        Integer vagas

) {}