package api.mapper.academico;

import api.dto.academico.planejamento.*;

import api.model.academico.Planejamento;
import api.model.academico.Turma;

public final class PlanejamentoMapper {

    private PlanejamentoMapper() { }

    public static Planejamento toEntity(
            PlanejamentoRequest request,
            Turma turma
    ) {
        return new Planejamento(
                turma,
                request.objetivos(),
                request.metodologia(),
                request.conteudoProgramatico(),
                request.criteriosAvaliacao()
        );
    }

    public static Planejamento toUpdate(
            Planejamento planejamento,
            PlanejamentoUpdateRequest request
    ) {
        if (request.objetivos() != null) {
            planejamento.setObjetivos(
                    request.objetivos()
            );
        }

        if (request.metodologia() != null) {
            planejamento.setMetodologia(
                    request.metodologia()
            );
        }

        if (request.conteudoProgramatico() != null) {
            planejamento.setConteudoProgramatico(
                    request.conteudoProgramatico()
            );
        }

        if (request.criteriosAvaliacao() != null) {
            planejamento.setCriteriosAvaliacao(
                    request.criteriosAvaliacao()
            );
        }

        return planejamento;
    }

    public static PlanejamentoResponse toResponse(
            Planejamento planejamento
    ) {
        return new PlanejamentoResponse(
                planejamento.getId(),
                planejamento.getTurma().getId(),
                planejamento.getObjetivos(),
                planejamento.getMetodologia(),
                planejamento.getConteudoProgramatico(),
                planejamento.getCriteriosAvaliacao()
        );
    }
}