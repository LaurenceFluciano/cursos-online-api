package api.dto.academico.curso;

import api.model.academico.EnumUnidadeDuracao;
import api.model.academico.StatusCurso;

public record CursoResponse(

    Long id,
    String nome,
    String descricao,
    String grau,
    Integer duracao,
    EnumUnidadeDuracao unidadeDuracao,
    Integer cargaHoraria,
    StatusCurso status,
    CursoDonoResponse dono

) {}
