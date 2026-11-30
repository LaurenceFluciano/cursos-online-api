package api.dto.academico.grade;

import api.dto.academico.disciplina.DisciplinaResponse;

public record GradeCursoResponse(

    Long id,
    Integer fase,
    Integer cargaHoraria,
    DisciplinaResponse disciplina

) {}