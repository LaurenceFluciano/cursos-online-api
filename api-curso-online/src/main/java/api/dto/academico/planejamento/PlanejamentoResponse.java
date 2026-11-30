package api.dto.academico.planejamento;

public record PlanejamentoResponse(

        Long id,

        Long turmaId,

        String objetivos,

        String metodologia,

        String conteudoProgramatico,

        String criteriosAvaliacao

) {}