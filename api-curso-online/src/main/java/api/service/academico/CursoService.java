package api.service.academico;
import api.dto.PageResponse;
import api.dto.academico.curso.*;
import api.mapper.PageMapper;
import api.mapper.academico.*;
import api.model.academico.*;
import api.model.identidade.Usuario;
import api.repository.academico.*;
import api.security.*;
import api.service.RecursoNaoEncontradoException;
import api.service.RegraDeNegocioException;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CursoService {

    private final CursoRepository repository;
    private final GradeCursoRepository grades;
    private final MatriculaRepository matriculas;
    private final TurmaRepository turmas;
    private final UsuarioAtual usuarioAtual;
    private final CursoAuthorization authorization;

    public CursoService(
        CursoRepository repository,
        GradeCursoRepository grades,
        MatriculaRepository matriculas,
        TurmaRepository turmas,
        UsuarioAtual usuarioAtual,
        CursoAuthorization authorization
    ) {
        this.repository = repository;
        this.grades = grades;
        this.matriculas = matriculas;
        this.turmas = turmas;
        this.usuarioAtual = usuarioAtual;
        this.authorization = authorization;
    }

    public PageResponse<CursoResponse> listar(Pageable pageable) {
        Usuario usuario = usuarioAtual.obter();

        Page<Curso> cursos;

        if (authorization.admin(usuario)) {

            cursos = repository.findAll(pageable);

        } else if (authorization.coordenador(usuario)) {

            cursos = repository.listarVisiveisAoCoordenador(
                    usuario.getId(),
                    StatusCurso.PUBLICADO,
                    pageable
            );

        } else if (authorization.membro(usuario)) {

            cursos = repository.findAllByStatus(
                    StatusCurso.PUBLICADO,
                    pageable
            );

        } else {

            cursos = Page.empty(pageable);
        }

        return PageMapper.toResponse(
                cursos.map(CursoMapper::toResponse)
        );
    }

    public CursoDetalheResponse buscarPorId(Long id) {
        Usuario usuario = usuarioAtual.obter();
        Curso curso = repository.findById(id).orElseThrow(this::naoEncontrado);
        if (!authorization.podeVisualizar(curso, usuario)) throw naoEncontrado();
        return CursoMapper.toDetalheResponse(curso, grades.findAllByCursoId(id).stream().map(GradeCursoMapper::toResponse).toList());
    }

    @Transactional
    public CursoResponse cadastrar(CursoRequest request) {
        Usuario usuario = usuarioAtual.obter();
        authorization.exigirGestor(usuario);
        exigirCargaHorariaCompativel(
                request.duracao(),
                request.unidadeDuracao(),
                request.cargaHoraria()
        );
        return CursoMapper.toResponse(
                repository.save(CursoMapper.toEntity(request, usuario))
        );
    }

    @Transactional
    public CursoResponse atualizar(Long id, CursoUpdateRequest request) {
        Curso curso = buscarParaAlteracao(id, TipoPermissaoCurso.EDITAR_CURSO);
        exigirCargaHorariaCompativel(
                request.duracao() != null ? request.duracao() : curso.getDuracao(),
                request.unidadeDuracao() != null
                        ? request.unidadeDuracao()
                        : curso.getUnidadeDuracao(),
                request.cargaHoraria() != null
                        ? request.cargaHoraria()
                        : curso.getCargaHoraria()
        );
        return CursoMapper.toResponse(repository.save(CursoMapper.toUpdate(curso, request)));
    }

    @Transactional
    public void remover(Long id) {
        Curso curso = buscarParaAlteracao(id, TipoPermissaoCurso.REMOVER);

        if (turmas.contarTurmasVinculadasAoCurso(id) > 0) {
            throw new RegraDeNegocioException(
                    "O curso não pode ser removido enquanto uma de suas disciplinas "
                    + "estiver vinculada a uma turma existente."
            );
        }
        if (grades.existsByCursoId(id)) {
            throw new RegraDeNegocioException(
                    "O curso não pode ser removido enquanto possuir itens na grade. "
                    + "Remova cada item pela rota da grade curricular."
            );
        }
        if (matriculas.existsByCursoId(id)) {
            throw new RegraDeNegocioException(
                    "O curso não pode ser removido enquanto possuir matrículas."
            );
        }

        repository.delete(curso);
    }

    @Transactional
    public CursoResponse publicar(Long id) {

        Curso curso = buscarParaAlteracao(
                id,
                TipoPermissaoCurso.PUBLICAR
        );

        Long cargaHorariaGrade =
                grades.somarCargaHorariaPorCursoId(id);

        if (cargaHorariaGrade.longValue()
                != curso.getCargaHoraria().longValue()) {

            throw new RegraDeNegocioException(
                    "A carga horária total da grade curricular deve ser "
                    + "igual à carga horária definida para o curso."
            );
        }

        curso.setStatus(StatusCurso.PUBLICADO);

        return CursoMapper.toResponse(
                repository.save(curso)
        );
    }

    @Transactional
    public CursoResponse despublicar(Long id) {

        Curso curso = buscarParaAlteracao(
                id,
                TipoPermissaoCurso.PUBLICAR
        );

        curso.setStatus(StatusCurso.EM_PLANEJAMENTO);

        return CursoMapper.toResponse(
                repository.save(curso)
        );
    }

    // Métodos auxiliares

    private void exigirCargaHorariaCompativel(
            Integer duracao,
            EnumUnidadeDuracao unidadeDuracao,
            Integer cargaHoraria
    ) {
        long limiteDeHoras = unidadeDuracao.converterParaHoras(duracao);
        if (cargaHoraria > limiteDeHoras) {
            throw new RegraDeNegocioException(
                    "A carga horária não pode ultrapassar "
                    + limiteDeHoras
                    + " horas correspondentes à duração informada."
            );
        }
    }

    private Curso buscarParaAlteracao(Long id, TipoPermissaoCurso permissao) {
        Usuario usuario = usuarioAtual.obter();
        authorization.exigirGestor(usuario);
        Curso curso = repository.buscarParaAlteracao(id).orElseThrow(this::naoEncontrado);
        if (!authorization.podeVisualizar(curso, usuario)) throw naoEncontrado();
        authorization.exigirPermissao(curso, usuario, permissao);
        return curso;
    }

    private RecursoNaoEncontradoException naoEncontrado() { 
        return new RecursoNaoEncontradoException("Curso nao encontrado."); 
    }
}
