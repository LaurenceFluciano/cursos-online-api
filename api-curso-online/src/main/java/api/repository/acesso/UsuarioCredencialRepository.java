package api.repository.acesso;

import api.model.acesso.UsuarioCredencial;

import jakarta.persistence.LockModeType;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioCredencialRepository
        extends JpaRepository<UsuarioCredencial, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM UsuarioCredencial c
        WHERE c.id = :id
        """)
    Optional<UsuarioCredencial> buscarParaAutenticacao(
            @Param("id") Long id
    );
}