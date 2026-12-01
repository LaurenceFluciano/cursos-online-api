package api.repository.identidade;

import api.model.identidade.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Usuario u WHERE u.id = :id")
    Optional<Usuario> buscarPorIdParaAtualizacao(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Usuario u WHERE LOWER(u.email) = :email")
    Optional<Usuario> buscarPorEmailParaAtualizacao(
            @Param("email") String email
    );

    @Modifying
    @Query(
        value = """
            INSERT INTO usuario (nome, email)
            VALUES (:nome, :email)
            ON CONFLICT (email) DO NOTHING
            """,
        nativeQuery = true
    )
    int inserirSeNaoExistir(
            @Param("nome") String nome,
            @Param("email") String email
    );

    boolean existsByEmail(String email);
}
