package api.dto.academico.matricula;

import java.time.LocalDate;

public record MatriculaResponse(

        Long id,
        String numero,
        MatriculaAlunoResponse aluno,
        MatriculaCursoResponse curso,
        LocalDate dataMatricula

) {}