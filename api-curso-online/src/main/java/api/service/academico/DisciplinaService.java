package api.service.academico;
import api.dto.PageResponse;
import api.dto.academico.disciplina.*;
import api.mapper.PageMapper;
import api.mapper.academico.DisciplinaMapper;
import api.model.academico.Disciplina;
import api.model.identidade.Usuario;
import api.repository.academico.DisciplinaRepository;
import api.security.*;
import api.service.RecursoNaoEncontradoException;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DisciplinaService {
    private final DisciplinaRepository repository;
    private final UsuarioAtual usuarioAtual;
    private final DisciplinaAuthorization authorization;

    public DisciplinaService(DisciplinaRepository repository, UsuarioAtual usuarioAtual, DisciplinaAuthorization authorization) {
        this.repository = repository;
        this.usuarioAtual = usuarioAtual;
        this.authorization = authorization;
    }

    public PageResponse<DisciplinaResponse> listar(Pageable pageable) {
        authorization.exigirGestor(usuarioAtual.obter());

        return PageMapper.toResponse(
                repository.findAll(pageable)
                        .map(DisciplinaMapper::toResponse)
        );
    }

    public DisciplinaResponse buscarPorId(Long id) {
        authorization.exigirGestor(usuarioAtual.obter());

        return DisciplinaMapper.toResponse(
            buscar(id)
        );
    }

    @Transactional
    public DisciplinaResponse cadastrar(DisciplinaRequest request) {
        Usuario usuario = usuarioAtual.obter();
        authorization.exigirGestor(usuario);

        return DisciplinaMapper.toResponse(
            repository
                .save(
                    DisciplinaMapper.toEntity(request, usuario)
                )
        );
    }

    @Transactional
    public DisciplinaResponse atualizar(Long id, DisciplinaUpdateRequest request) {
        Usuario usuario = usuarioAtual.obter();
        authorization.exigirGestor(usuario);
        Disciplina disciplina = buscar(id);
        authorization.exigirEdicao(disciplina, usuario);

        return DisciplinaMapper.toResponse(
            repository
                .save(
                    DisciplinaMapper.toUpdate(disciplina, request)
                )
        );
    }

    @Transactional
    public void remover(Long id) {
        Usuario usuario = usuarioAtual.obter();
        authorization.exigirGestor(usuario);
        Disciplina disciplina = buscar(id);
        authorization.exigirEdicao(disciplina, usuario);
        repository.delete(disciplina);
    }

    // Métodos auxiliares

    private Disciplina buscar(Long id) {
        return repository.findById(id)
            .orElseThrow(
                () -> new RecursoNaoEncontradoException("Disciplina nao encontrada.")
            );
    }
}
