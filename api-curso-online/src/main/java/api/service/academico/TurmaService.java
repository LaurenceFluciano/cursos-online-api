package api.service.academico;

import api.dto.PageResponse;
import api.dto.academico.turma.*;

import api.mapper.PageMapper;
import api.mapper.academico.TurmaMapper;

import api.model.academico.Disciplina;
import api.model.academico.Turma;
import api.model.identidade.Usuario;

import api.repository.academico.DisciplinaRepository;
import api.repository.academico.TurmaRepository;
import api.repository.identidade.UsuarioRepository;

import api.security.CursoAuthorization;
import api.security.UsuarioAtual;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class TurmaService {

    private final TurmaRepository repository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;

    private final UsuarioAtual usuarioAtual;
    private final CursoAuthorization authorization;

    public TurmaService(
            TurmaRepository repository,
            DisciplinaRepository disciplinaRepository,
            UsuarioRepository usuarioRepository,
            UsuarioAtual usuarioAtual,
            CursoAuthorization authorization
    ) {
        this.repository = repository;
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioAtual = usuarioAtual;
        this.authorization = authorization;
    }

    public PageResponse<TurmaResponse> listar(
            Pageable pageable
    ) {
        Usuario usuario = usuarioAtual.obter();

        Page<Turma> turmas;

        if (authorization.admin(usuario)) {

            turmas = repository.findAll(pageable);

        } else {

            turmas = repository.findAllByDonoId(
                    usuario.getId(),
                    pageable
            );
        }

        return PageMapper.toResponse(
                turmas.map(TurmaMapper::toResponse)
        );
    }

    public TurmaResponse buscarPorId(Long id) {
        Turma turma = buscarTurma(id);

        return TurmaMapper.toResponse(turma);
    }

    @Transactional
    public TurmaResponse cadastrar(TurmaRequest request) {

        Usuario dono = usuarioAtual.obter();

        Disciplina disciplina = buscarDisciplina(
                request.disciplinaId()
        );

        Turma turma = TurmaMapper.toEntity(
                request,
                disciplina,
                dono
        );

        return TurmaMapper.toResponse(
                repository.save(turma)
        );
    }

    @Transactional
    public TurmaResponse atualizar(
            Long id,
            TurmaUpdateRequest request
    ) {
        Turma turma = buscarTurma(id);


        Disciplina disciplina = null;

        if (request.disciplinaId() != null) {
            disciplina = buscarDisciplina(
                    request.disciplinaId()
            );
        }

        TurmaMapper.toUpdate(
                turma,
                request,
                disciplina
        );

        return TurmaMapper.toResponse(
                repository.save(turma)
        );
    }

    @Transactional
    public void remover(Long id) {

        Turma turma = buscarTurma(id);


        repository.delete(turma);
    }

    @Transactional
    public TurmaResponse vincularProfessor(
            Long id,
            TurmaProfessorRequest request
    ) {
        Turma turma = buscarTurma(id);

        Usuario professor = usuarioRepository
                .findById(request.professorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Professor não encontrado."
                ));

        turma.setProfessor(professor);

        return TurmaMapper.toResponse(
                repository.save(turma)
        );
    }

    @Transactional
    public void desvincularProfessor(Long id) {

        Turma turma = buscarTurma(id);


        turma.setProfessor(null);

        repository.save(turma);
    }

    private Turma buscarTurma(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Turma não encontrada."
                ));
    }

    private Disciplina buscarDisciplina(Long id) {

        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Disciplina não encontrada."
                ));
    }
}