package api.dto.academico.planejamento;

public record PlanejamentoUpdateRequest(

        String objetivos,

        String metodologia,

        String conteudoProgramatico,

        String criteriosAvaliacao

) {}