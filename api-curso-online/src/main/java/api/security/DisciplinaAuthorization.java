package api.security;
import api.model.acesso.Papel;
import api.model.academico.Disciplina;
import api.model.identidade.Usuario;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
@Component
public class DisciplinaAuthorization {
    public void exigirGestor(Usuario usuario) {
        if (!usuario.getPapeis().contains(Papel.ADMIN) && !usuario.getPapeis().contains(Papel.COORDENADOR)) negar();
    }
    public void exigirEdicao(Disciplina disciplina, Usuario usuario) {
        if (usuario.getPapeis().contains(Papel.ADMIN)) return;
        if (!usuario.getPapeis().contains(Papel.COORDENADOR)
                || !disciplina.getDono().getId().equals(usuario.getId())) negar();
    }
    private void negar() { throw new AccessDeniedException("Voce nao possui permissao para esta disciplina."); }
}
