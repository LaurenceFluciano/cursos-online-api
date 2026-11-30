package api.dto.academico.curso;
import api.model.academico.TipoPermissaoCurso;
import jakarta.validation.constraints.*;

public record CursoPermissaoRequest(
    @NotNull @Positive Long usuarioId,
    @NotNull TipoPermissaoCurso permissao
) { }
