package api.service.academico;

import api.dto.academico.grade.*;
import api.mapper.academico.GradeCursoMapper;
import api.model.academico.*;
import api.model.identidade.Usuario;
import api.repository.academico.*;
import api.security.*;

import api.service.RecursoNaoEncontradoException;
import api.service.RegraDeNegocioException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GradeCursoService {

    private final GradeCursoRepository repository;
    private final CursoRepository cursos;
    private final DisciplinaRepository disciplinas;
    private final TurmaRepository turmas;
    private final UsuarioAtual usuarioAtual;
    private final CursoAuthorization authorization;

    public GradeCursoService(
            GradeCursoRepository repository,
            CursoRepository cursos,
            DisciplinaRepository disciplinas,
            TurmaRepository turmas,
            UsuarioAtual usuarioAtual,
            CursoAuthorization authorization
    ) {
        this.repository = repository;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
        this.turmas = turmas;
        this.usuarioAtual = usuarioAtual;
        this.authorization = authorization;
    }

    public List<GradeCursoResponse> listar(Long idCurso) {

        Usuario usuario = usuarioAtual.obter();

        Curso curso = cursos.findById(idCurso)
                .orElseThrow(this::cursoNaoEncontrado);

        if (!authorization.podeVisualizar(curso, usuario)) {
            throw cursoNaoEncontrado();
        }

        return repository.findAllByCursoId(idCurso)
                .stream()
                .map(GradeCursoMapper::toResponse)
                .toList();
    }

    public GradeCursoResponse buscarPorId(Long idCurso, Long idGrade) {
        Usuario usuario = usuarioAtual.obter();
        Curso curso = cursos.findById(idCurso)
                .orElseThrow(this::cursoNaoEncontrado);

        if (!authorization.podeVisualizar(curso, usuario)) {
            throw cursoNaoEncontrado();
        }

        return GradeCursoMapper.toResponse(buscarGrade(idCurso, idGrade));
    }

    @Transactional
    public GradeCursoResponse cadastrar(
            Long idCurso,
            GradeCursoRequest request
    ) {
        Curso curso = exigirEdicao(idCurso);

        Disciplina disciplina = buscarDisciplina(
                request.disciplinaId()
        );

        // RN-01
        exigirDisciplinaUnica(
                idCurso,
                disciplina.getId(),
                null
        );

        GradeCurso grade = GradeCursoMapper.toEntity(
                request,
                curso,
                disciplina
        );

        return GradeCursoMapper.toResponse(
                repository.save(grade)
        );
    }

    @Transactional
    public GradeCursoResponse atualizar(
            Long idCurso,
            Long idGrade,
            GradeCursoUpdateRequest request
    ) {
        exigirEdicao(idCurso);

        GradeCurso grade = buscarGrade(
                idCurso,
                idGrade
        );

        Disciplina disciplina = null;

        if (request.disciplinaId() != null) {

            if (!request.disciplinaId().equals(grade.getDisciplina().getId())) {
                exigirDisciplinaNaoVinculada(grade);
            }

            disciplina = buscarDisciplina(
                    request.disciplinaId()
            );

            // RN-01
            exigirDisciplinaUnica(
                    idCurso,
                    disciplina.getId(),
                    idGrade
            );
        }

        return GradeCursoMapper.toResponse(
                repository.save(
                        GradeCursoMapper.toUpdate(
                                grade,
                                request,
                                disciplina
                        )
                )
        );
    }

    @Transactional
    public void remover(
            Long idCurso,
            Long idGrade
    ) {
        exigirEdicao(idCurso);

        GradeCurso grade = buscarGrade(idCurso, idGrade);
        exigirDisciplinaNaoVinculada(grade);

        repository.delete(grade);
    }

    // Métodos auxiliares

    private void exigirDisciplinaUnica(
            Long idCurso,
            Long idDisciplina,
            Long idGrade
    ) {
        boolean existe;

        if (idGrade == null) {

            existe = repository.existsByCursoIdAndDisciplinaId(
                    idCurso,
                    idDisciplina
            );

        } else {

            existe = repository.existsByCursoIdAndDisciplinaIdAndIdNot(
                    idCurso,
                    idDisciplina,
                    idGrade
            );
        }

        if (existe) {
            throw new RegraDeNegocioException(
                    "A disciplina já integra a grade curricular deste curso."
            );
        }
    }

    private void exigirDisciplinaNaoVinculada(GradeCurso grade) {
        if (turmas.existsByDisciplinaId(grade.getDisciplina().getId())) {
            throw new RegraDeNegocioException(
                    "O item da grade não pode ser removido ou trocar de disciplina "
                    + "enquanto essa disciplina estiver vinculada a uma turma existente."
            );
        }
    }

    private Curso exigirEdicao(Long idCurso) {

        Usuario usuario = usuarioAtual.obter();

        authorization.exigirGestor(usuario);

        Curso curso = cursos.buscarParaAlteracao(idCurso)
                .orElseThrow(this::cursoNaoEncontrado);

        if (!authorization.podeVisualizar(curso, usuario)) {
            throw cursoNaoEncontrado();
        }

        authorization.exigirPermissao(
                curso,
                usuario,
                TipoPermissaoCurso.EDITAR_GRADE
        );

        return curso;
    }

    private Disciplina buscarDisciplina(Long id) {

        return disciplinas.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Disciplina não encontrada."
                        )
                );
    }

    private GradeCurso buscarGrade(
            Long idCurso,
            Long idGrade
    ) {
        return repository.findByIdAndCursoId(idGrade, idCurso)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Item da grade não encontrado."
                        )
                );
    }

    private RecursoNaoEncontradoException cursoNaoEncontrado() {

        return new RecursoNaoEncontradoException(
                "Curso não encontrado."
        );
    }
}
