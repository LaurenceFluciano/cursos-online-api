package api.dto.academico.horario;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record GradeHorarioTurmaUpdateRequest(

        DayOfWeek diaSemana,

        LocalTime horaInicio,

        LocalTime horaFim

) {}