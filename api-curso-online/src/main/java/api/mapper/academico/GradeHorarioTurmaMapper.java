package api.mapper.academico;

import api.dto.academico.horario.*;

import api.model.academico.GradeHorarioTurma;
import api.model.academico.Turma;

public final class GradeHorarioTurmaMapper {

    private GradeHorarioTurmaMapper() { }

    public static GradeHorarioTurma toEntity(
            GradeHorarioTurmaRequest request,
            Turma turma
    ) {
        return new GradeHorarioTurma(
                turma,
                request.diaSemana(),
                request.horaInicio(),
                request.horaFim()
        );
    }

    public static GradeHorarioTurma toUpdate(
            GradeHorarioTurma horario,
            GradeHorarioTurmaUpdateRequest request
    ) {

        if (request.diaSemana() != null) {
            horario.setDiaSemana(request.diaSemana());
        }

        if (request.horaInicio() != null) {
            horario.setHoraInicio(request.horaInicio());
        }

        if (request.horaFim() != null) {
            horario.setHoraFim(request.horaFim());
        }

        return horario;
    }

    public static GradeHorarioTurmaResponse toResponse(
            GradeHorarioTurma horario
    ) {
        return new GradeHorarioTurmaResponse(
                horario.getId(),
                horario.getTurma().getId(),
                horario.getDiaSemana(),
                horario.getHoraInicio(),
                horario.getHoraFim()
        );
    }
}