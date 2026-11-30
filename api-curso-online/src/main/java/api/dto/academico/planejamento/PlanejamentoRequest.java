package api.dto.academico.planejamento;

public record PlanejamentoRequest(

        String objetivos,

        String metodologia,

        String conteudoProgramatico,

        String criteriosAvaliacao

) {}