package api.mapper.academico;

import api.dto.academico.enturmacao.*;

import api.model.academico.Enturmacao;
import api.model.academico.Matricula;
import api.model.academico.Turma;

public final class EnturmacaoMapper {

    private EnturmacaoMapper() { }

    public static Enturmacao toEntity(
            EnturmacaoRequest request,
            Matricula matricula,
            Turma turma
    ) {
        return new Enturmacao(
                matricula,
                turma,
                request.dataEnturmacao()
        );
    }

    public static EnturmacaoResponse toResponse(
            Enturmacao enturmacao
    ) {
        return new EnturmacaoResponse(

                enturmacao.getId(),

                MatriculaMapper.toResponse(
                        enturmacao.getMatricula()
                ),

                new EnturmacaoTurmaResponse(
                        enturmacao.getTurma().getId(),
                        enturmacao.getTurma().getNome()
                ),

                enturmacao.getDataEnturmacao(),

                enturmacao.getStatus()
        );
    }
}