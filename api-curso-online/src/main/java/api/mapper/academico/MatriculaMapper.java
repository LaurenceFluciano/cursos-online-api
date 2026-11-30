package api.mapper.academico;

import api.dto.academico.matricula.*;

import api.model.academico.Curso;
import api.model.academico.Matricula;
import api.model.identidade.Usuario;

public final class MatriculaMapper {

    private MatriculaMapper() { }

    public static Matricula toEntity(
            MatriculaRequest request,
            Usuario aluno,
            Curso curso
    ) {
        return new Matricula(
                request.numero(),
                aluno,
                curso,
                request.dataMatricula()
        );
    }

    public static void toUpdate(
            Matricula matricula,
            MatriculaUpdateRequest request
    ) {
        if (request.numero() != null) {
            matricula.setNumero(request.numero());
        }

        if (request.dataMatricula() != null) {
            matricula.setDataMatricula(
                    request.dataMatricula()
            );
        }
    }

    public static MatriculaResponse toResponse(
            Matricula matricula
    ) {
        return new MatriculaResponse(
                matricula.getId(),
                matricula.getNumero(),

                new MatriculaAlunoResponse(
                        matricula.getAluno().getId(),
                        matricula.getAluno().getNome()
                ),

                new MatriculaCursoResponse(
                        matricula.getCurso().getId(),
                        matricula.getCurso().getNome()
                ),

                matricula.getDataMatricula()
        );
    }
}