package api.dto.academico.curso;

import api.model.academico.EnumUnidadeDuracao;
import api.model.academico.StatusCurso;

import api.dto.academico.grade.GradeCursoResponse;

import java.util.List;

public record CursoDetalheResponse(

    Long id,
    String nome,
    String descricao,
    String grau,
    Integer duracao,
    EnumUnidadeDuracao unidadeDuracao,
    Integer cargaHoraria,
    StatusCurso status,
    CursoDonoResponse dono,
    List<GradeCursoResponse> gradeDoCurso

) {}
