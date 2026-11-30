package api.repository.academico;
import api.model.academico.Curso;
import api.model.academico.StatusCurso;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    Page<Curso> findAllByStatus(StatusCurso status, Pageable pageable);

    @Query("""
        SELECT c FROM Curso c WHERE c.status = :status OR c.dono.id = :usuarioId
        OR EXISTS (SELECT p.id FROM CursoPermissao p
                   WHERE p.curso = c AND p.usuario.id = :usuarioId)
        """)
    Page<Curso> listarVisiveisAoCoordenador(@Param("usuarioId") Long usuarioId,
            @Param("status") StatusCurso status, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Curso c WHERE c.id = :id")
    Optional<Curso> buscarParaAlteracao(@Param("id") Long id);
}
