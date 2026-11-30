package api.dto.academico.curso;
import api.model.academico.TipoPermissaoCurso;
import java.time.Instant;
public record CursoPermissaoResponse(Long id, Long cursoId, Long usuarioId,
        String nomeUsuario, TipoPermissaoCurso permissao, Instant concedidoEm,
        Long concedidoPorId) { }
