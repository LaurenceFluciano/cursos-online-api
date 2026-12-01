package api.service.academico;

import api.dto.PageResponse;
import api.dto.academico.turma.*;
import api.mapper.PageMapper;
import api.mapper.academico.TurmaMapper;
import api.model.academico.*;
import api.model.acesso.Papel;
import api.model.identidade.Usuario;
import api.repository.academico.*;
import api.repository.identidade.UsuarioRepository;
import api.security.TurmaAuthorization;
import api.security.UsuarioAtual;
import api.service.RecursoNaoEncontradoException;
import api.service.RegraDeNegocioException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class TurmaService {

    private final TurmaRepository repository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;
    private final EnturmacaoRepository enturmacaoRepository;
    private final PlanejamentoRepository planejamentoRepository;
    private final UsuarioAtual usuarioAtual;
    private final TurmaAuthorization authorization;

    public TurmaService(
            TurmaRepository repository,
            DisciplinaRepository disciplinaRepository,
            UsuarioRepository usuarioRepository,
            EnturmacaoRepository enturmacaoRepository,
            PlanejamentoRepository planejamentoRepository,
            UsuarioAtual usuarioAtual,
            TurmaAuthorization authorization
    ) {
        this.repository = repository;
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.enturmacaoRepository = enturmacaoRepository;
        this.planejamentoRepository = planejamentoRepository;
        this.usuarioAtual = usuarioAtual;
        this.authorization = authorization;
    }

    public PageResponse<TurmaResponse> listar(Pageable pageable) {
        Usuario usuario = usuarioAtual.obter();
        Page<Turma> turmas;

        if (authorization.admin(usuario)) {
            turmas = repository.findAll(pageable);
        } else if (authorization.coordenador(usuario)) {
            turmas = repository.findAllByDonoId(usuario.getId(), pageable);
        } else if (usuario.getPapeis().contains(Papel.PROFESSOR)) {
            turmas = repository.findAllVisiveisAoProfessor(
                    usuario.getId(), LocalDate.now(), pageable
            );
        } else if (usuario.getPapeis().contains(Papel.ALUNO)) {
            turmas = repository.findAllVisiveisAoAluno(
                    usuario.getId(), EnumStatusEnturmacao.CANCELADO, pageable
            );
        } else {
            turmas = Page.empty(pageable);
        }

        return PageMapper.toResponse(turmas.map(TurmaMapper::toResponse));
    }

    public TurmaResponse buscarPorId(Long id) {
        Turma turma = buscarTurma(id);
        authorization.exigirConsulta(turma, usuarioAtual.obter());
        return TurmaMapper.toResponse(turma);
    }

    @Transactional
    public TurmaResponse cadastrar(TurmaRequest request) {
        Usuario dono = usuarioAtual.obter();
        authorization.exigirGestor(dono);
        Disciplina disciplina = buscarDisciplina(request.disciplinaId());
        Turma turma = TurmaMapper.toEntity(request, disciplina, dono);
        return TurmaMapper.toResponse(repository.save(turma));
    }

    @Transactional
    public TurmaResponse atualizar(Long id, TurmaUpdateRequest request) {
        Turma turma = buscarParaGerenciar(id);
        Disciplina disciplina = request.disciplinaId() == null
                ? null
                : buscarDisciplina(request.disciplinaId());

        TurmaMapper.toUpdate(turma, request, disciplina);
        return TurmaMapper.toResponse(repository.save(turma));
    }

    @Transactional
    public void remover(Long id) {
        Turma turma = buscarParaGerenciar(id);

        if (enturmacaoRepository.existsByTurmaId(id)) {
            throw new RegraDeNegocioException(
                    "A turma não pode ser removida enquanto possuir enturmações."
            );
        }
        if (planejamentoRepository.existsByTurmaId(id)) {
            throw new RegraDeNegocioException(
                    "A turma não pode ser removida enquanto possuir planejamento acadêmico."
            );
        }

        repository.delete(turma);
    }

    @Transactional
    public TurmaResponse vincularProfessor(
            Long id,
            TurmaProfessorRequest request
    ) {
        Turma turma = buscarParaGerenciar(id);
        Usuario professor = usuarioRepository.findById(request.professorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Professor não encontrado."
                ));

        if (!professor.getPapeis().contains(Papel.PROFESSOR)) {
            throw new RegraDeNegocioException(
                    "O usuário informado não possui o papel PROFESSOR."
            );
        }

        turma.setProfessor(professor);
        return TurmaMapper.toResponse(repository.save(turma));
    }

    @Transactional
    public void desvincularProfessor(Long id) {
        Turma turma = buscarParaGerenciar(id);
        turma.setProfessor(null);
        repository.save(turma);
    }

    private Turma buscarParaGerenciar(Long id) {
        Turma turma = repository.buscarParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Turma não encontrada."
                ));
        authorization.exigirGestaoDaTurma(turma, usuarioAtual.obter());
        return turma;
    }

    private Turma buscarTurma(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Turma não encontrada."
                ));
    }

    private Disciplina buscarDisciplina(Long id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Disciplina não encontrada."
                ));
    }
}
