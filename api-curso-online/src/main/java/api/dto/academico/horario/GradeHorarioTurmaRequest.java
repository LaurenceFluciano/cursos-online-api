package api.dto.academico.horario;

import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record GradeHorarioTurmaRequest(

        @NotNull
        DayOfWeek diaSemana,

        @NotNull
        LocalTime horaInicio,

        @NotNull
        LocalTime horaFim

) {}