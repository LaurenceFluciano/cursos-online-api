package api.mapper.academico;
import api.dto.academico.disciplina.*;
import api.model.academico.Disciplina;
import api.model.identidade.Usuario;
public final class DisciplinaMapper {
    private DisciplinaMapper() { }
    public static Disciplina toEntity(DisciplinaRequest r, Usuario dono) { return new Disciplina(r.nome(), dono); }
    public static Disciplina toUpdate(Disciplina d, DisciplinaUpdateRequest r) {
        if (r.nome() != null) d.setNome(r.nome());
        return d;
    }
    public static DisciplinaResponse toResponse(Disciplina d) { return new DisciplinaResponse(d.getId(), d.getNome()); }
}
