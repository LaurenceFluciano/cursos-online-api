package api.dto.academico.enturmacao;

import api.dto.academico.matricula.MatriculaResponse;
import api.model.academico.EnumStatusEnturmacao;

import java.time.LocalDate;

public record EnturmacaoResponse(

        Long id,

        MatriculaResponse matricula,

        EnturmacaoTurmaResponse turma,

        LocalDate dataEnturmacao,

        EnumStatusEnturmacao status

) {}