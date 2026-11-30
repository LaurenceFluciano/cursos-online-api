package api.security;

import api.model.academico.*;
import api.model.acesso.Papel;
import api.model.identidade.Usuario;
import api.repository.academico.CursoPermissaoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class CursoAuthorization {
    private final CursoPermissaoRepository repository;
    public CursoAuthorization(CursoPermissaoRepository repository) { this.repository = repository; }

    public boolean admin(Usuario usuario) { return usuario.getPapeis().contains(Papel.ADMIN); }
    public boolean coordenador(Usuario usuario) { return usuario.getPapeis().contains(Papel.COORDENADOR); }
    public boolean membro(Usuario usuario) {
        return admin(usuario) || coordenador(usuario) || usuario.getPapeis().contains(Papel.PROFESSOR)
                || usuario.getPapeis().contains(Papel.ALUNO);
    }
    public boolean podeVisualizar(Curso curso, Usuario usuario) {
        if (admin(usuario)) return true;
        if (membro(usuario) && curso.getStatus() == StatusCurso.PUBLICADO) return true;
        return coordenador(usuario) && (curso.getDono().getId().equals(usuario.getId())
                || repository.existsByCursoIdAndUsuarioId(curso.getId(), usuario.getId()));
    }
    public boolean podeExecutar(Curso curso, Usuario usuario, TipoPermissaoCurso permissao) {
        if (admin(usuario)) return true;
        return coordenador(usuario) && (curso.getDono().getId().equals(usuario.getId())
                || repository.existsByCursoIdAndUsuarioIdAndPermissao(curso.getId(), usuario.getId(), permissao));
    }
    public void exigirGestor(Usuario usuario) {
        if (!admin(usuario) && !coordenador(usuario)) negar();
    }
    public void exigirAdmin(Usuario usuario) { if (!admin(usuario)) negar(); }
    public void exigirPermissao(Curso curso, Usuario usuario, TipoPermissaoCurso permissao) {
        if (!podeExecutar(curso, usuario, permissao)) negar();
    }
    private void negar() { throw new AccessDeniedException("Voce nao possui permissao para esta operacao."); }
}
