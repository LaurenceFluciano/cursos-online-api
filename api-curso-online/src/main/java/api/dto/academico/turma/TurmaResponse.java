package api.dto.academico.turma;

import api.model.academico.Modalidade;
import api.model.academico.EnumTipoPeriodoTurma;
import api.model.academico.EnumTurnoTurma;
import api.model.academico.EnumStatusTurma;

import java.time.LocalDate;

public record TurmaResponse(

        Long id,
        String nome,

        TurmaDisciplinaResponse disciplina,
        TurmaProfessorResponse professor,
        TurmaDonoResponse dono,

        Modalidade modalidade,
        String periodoLetivo,
        EnumTipoPeriodoTurma tipoPeriodo,
        EnumTurnoTurma turno,

        LocalDate dataInicio,
        LocalDate dataInicioAulas,
        LocalDate dataFimAulas,
        LocalDate dataFim,

        Integer cargaHoraria,
        Integer vagas,

        EnumStatusTurma status

) {}