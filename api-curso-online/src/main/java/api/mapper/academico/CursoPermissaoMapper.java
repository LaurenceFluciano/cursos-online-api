package api.mapper.academico;
import api.dto.academico.curso.CursoPermissaoResponse;
import api.model.academico.CursoPermissao;
public final class CursoPermissaoMapper {
    private CursoPermissaoMapper() { }
    public static CursoPermissaoResponse toResponse(CursoPermissao p) {
        return new CursoPermissaoResponse(p.getId(), p.getCurso().getId(), p.getUsuario().getId(),
                p.getUsuario().getNome(), p.getPermissao(), p.getConcedidoEm(), p.getConcedidoPor().getId());
    }
}
