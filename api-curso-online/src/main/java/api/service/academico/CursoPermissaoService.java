package api.service.academico;
import api.dto.academico.curso.*;
import api.mapper.academico.CursoPermissaoMapper;
import api.model.academico.*;
import api.model.identidade.Usuario;
import api.repository.academico.*;
import api.repository.identidade.UsuarioRepository;
import api.security.*;
import api.service.RecursoNaoEncontradoException;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.List;


// Service responsável por conceder as permissões em gerenciamento de cursos 
// para cada membro que tenha o papel coordenador
@Service
@Transactional(readOnly = true)
public class CursoPermissaoService {

    private final CursoPermissaoRepository repository;
    private final CursoRepository cursos;
    private final UsuarioRepository usuarios;
    private final UsuarioAtual usuarioAtual;
    private final CursoAuthorization authorization;
    private final Clock relogio;

    public CursoPermissaoService(
        CursoPermissaoRepository repository, 
        CursoRepository cursos, 
        UsuarioRepository usuarios,
        UsuarioAtual usuarioAtual, 
        CursoAuthorization authorization, 
        Clock relogio
    ) {
        this.repository = repository;
        this.cursos = cursos;
        this.usuarios = usuarios;
        this.usuarioAtual = usuarioAtual;
        this.authorization = authorization;
        this.relogio = relogio;
    }

    public List<CursoPermissaoResponse> listar(Long idCurso) {
        authorization.exigirAdmin(usuarioAtual.obter());
        if (!cursos.existsById(idCurso)) throw cursoNaoEncontrado();
        return repository
            .findAllByCursoId(idCurso)
            .stream()
            .map(CursoPermissaoMapper::toResponse)
            .toList();
    }
    
    @Transactional
    public CursoPermissaoResponse conceder(Long idCurso, CursoPermissaoRequest request) {

        Usuario admin = usuarioAtual.obter();
        authorization.exigirAdmin(admin);

        Curso curso = cursos.buscarParaAlteracao(idCurso)
            .orElseThrow(this::cursoNaoEncontrado);

        Usuario destinatario = usuarios
            .findById(request.usuarioId())
            .orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario nao encontrado.")
            );
        
        if (!authorization.coordenador(destinatario)) 
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O destinatario deve ser coordenador.");
        
        if (repository.existsByCursoIdAndUsuarioIdAndPermissao(idCurso, destinatario.getId(), request.permissao())) 
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Permissao ja concedida.");
        
        return CursoPermissaoMapper.toResponse(repository.save(new CursoPermissao(curso, destinatario,
                request.permissao(), relogio.instant(), admin)));
    }

    @Transactional
    public void revogar(Long idCurso, Long idPermissao) {
        authorization.exigirAdmin(usuarioAtual.obter());
        
        cursos.buscarParaAlteracao(idCurso)
            .orElseThrow(this::cursoNaoEncontrado);
        
        repository.delete(
            repository.findByIdAndCursoId(idPermissao, idCurso)
                .orElseThrow(() ->
                    new RecursoNaoEncontradoException("Permissao nao encontrada.")
                )
        );
    }

    private RecursoNaoEncontradoException cursoNaoEncontrado() { 
        return new RecursoNaoEncontradoException("Curso nao encontrado."); 
    }
}
