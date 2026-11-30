package api.mapper.academico;
import api.dto.academico.grade.*;
import api.model.academico.*;
public final class GradeCursoMapper {
    private GradeCursoMapper() { }
    public static GradeCurso toEntity(GradeCursoRequest r, Curso c, Disciplina d) { return new GradeCurso(c, d, r.fase(), r.cargaHoraria()); }
    public static GradeCurso toUpdate(GradeCurso g, GradeCursoUpdateRequest r, Disciplina d) {
        if (d != null) g.setDisciplina(d);
        if (r.fase() != null) g.setFase(r.fase());
        if (r.cargaHoraria() != null) g.setCargaHoraria(r.cargaHoraria());
        return g;
    }
    public static GradeCursoResponse toResponse(GradeCurso g) { return new GradeCursoResponse(g.getId(), g.getFase(), g.getCargaHoraria(), DisciplinaMapper.toResponse(g.getDisciplina())); }
}
