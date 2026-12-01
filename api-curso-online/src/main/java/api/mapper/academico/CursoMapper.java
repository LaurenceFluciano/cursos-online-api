package api.mapper.academico;
import api.dto.academico.curso.*;
import api.dto.academico.grade.GradeCursoResponse;
import api.model.academico.Curso;
import api.model.identidade.Usuario;
import java.util.List;
public final class CursoMapper {
    private CursoMapper() { }
    public static Curso toEntity(CursoRequest request, Usuario dono) {
        return new Curso(request.nome(), request.descricao(), request.grau(), request.duracao(), request.unidadeDuracao(), request.cargaHoraria(), dono);
    }
    public static Curso toUpdate(Curso curso, CursoUpdateRequest request) {
        if (request.nome() != null) curso.setNome(request.nome());
        if (request.descricao() != null) curso.setDescricao(request.descricao());
        if (request.grau() != null) curso.setGrau(request.grau());
        if (request.duracao() != null) curso.setDuracao(request.duracao());
        if (request.unidadeDuracao() != null) curso.setUnidadeDuracao(request.unidadeDuracao());
        if (request.cargaHoraria() != null) curso.setCargaHoraria(request.cargaHoraria());
        return curso;
    }
    public static CursoResponse toResponse(Curso c) {
        return new CursoResponse(c.getId(), c.getNome(), c.getDescricao(), c.getGrau(), c.getDuracao(), c.getUnidadeDuracao(), c.getCargaHoraria(), c.getStatus(), dono(c));
    }
    public static CursoDetalheResponse toDetalheResponse(Curso c, List<GradeCursoResponse> grade) {
        return new CursoDetalheResponse(c.getId(), c.getNome(), c.getDescricao(), c.getGrau(), c.getDuracao(), c.getUnidadeDuracao(), c.getCargaHoraria(), c.getStatus(), dono(c), grade);
    }
    private static CursoDonoResponse dono(Curso c) { return new CursoDonoResponse(c.getDono().getId(), c.getDono().getNome()); }
}
