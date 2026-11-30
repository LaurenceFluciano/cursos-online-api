package api.dto.academico.horario;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record GradeHorarioTurmaResponse(

        Long id,

        Long turmaId,

        DayOfWeek diaSemana,

        LocalTime horaInicio,

        LocalTime horaFim

) {}