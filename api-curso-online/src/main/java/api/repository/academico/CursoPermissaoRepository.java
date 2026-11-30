package api.repository.academico;
import api.model.academico.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface CursoPermissaoRepository extends JpaRepository<CursoPermissao, Long> {
    boolean existsByCursoIdAndUsuarioId(Long cursoId, Long usuarioId);
    boolean existsByCursoIdAndUsuarioIdAndPermissao(Long cursoId, Long usuarioId, TipoPermissaoCurso permissao);
    List<CursoPermissao> findAllByCursoId(Long cursoId);
    Optional<CursoPermissao> findByIdAndCursoId(Long id, Long cursoId);
}
