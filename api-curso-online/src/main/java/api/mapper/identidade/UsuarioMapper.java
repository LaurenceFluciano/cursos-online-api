package api.mapper.identidade;

import api.dto.identidade.UsuarioRequest;
import api.dto.identidade.UsuarioUpdateRequest;
import api.dto.identidade.UsuarioResponse;
import api.model.identidade.Usuario;

import java.util.HashSet;
import java.util.Set;

public final class UsuarioMapper {

    private UsuarioMapper() { }

    public static Usuario toEntity(UsuarioRequest request) {
        Usuario usuario = new Usuario(request.nome(), request.email());
        usuario.setPapeis(new HashSet<>(request.papeis()));
        return usuario;
    }

    public static Usuario toUpdate(Usuario usuario, UsuarioUpdateRequest request) {
        if (request.nome() != null) {
            usuario.setNome(request.nome());
        }
        if (request.email() != null) {
            usuario.setEmail(request.email());
        }
        if (request.papeis() != null) {
            usuario.setPapeis(new HashSet<>(request.papeis()));
        }
        return usuario;
    }

    public static UsuarioResponse toResponse(Usuario usuario, boolean acessoAtivo) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                Set.copyOf(usuario.getPapeis()),
                acessoAtivo
        );
    }
}
