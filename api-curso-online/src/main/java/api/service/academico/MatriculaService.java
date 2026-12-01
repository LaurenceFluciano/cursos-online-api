package api.service.academico;

import api.dto.PageResponse;
import api.dto.academico.matricula.*;

import api.mapper.PageMapper;
import api.mapper.academico.MatriculaMapper;

import api.model.academico.Curso;
import api.model.academico.Matricula;
import api.model.identidade.Usuario;

import api.repository.academico.CursoRepository;
import api.repository.academico.EnturmacaoRepository;
import api.repository.academico.MatriculaRepository;
import api.repository.identidade.UsuarioRepository;
import api.service.RecursoNaoEncontradoException;
import api.service.RegraDeNegocioException;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MatriculaService {

    private final MatriculaRepository repository;
    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EnturmacaoRepository enturmacaoRepository;

    public MatriculaService(
            MatriculaRepository repository,
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository,
            EnturmacaoRepository enturmacaoRepository
    ) {
        this.repository = repository;
        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
        this.enturmacaoRepository = enturmacaoRepository;
    }

    public PageResponse<MatriculaResponse> listar(
            Long idCurso,
            Pageable pageable
    ) {
        buscarCurso(idCurso);

        return PageMapper.toResponse(
                repository.findAllByCursoId(idCurso, pageable)
                        .map(MatriculaMapper::toResponse)
        );
    }

    public MatriculaResponse buscarPorId(
            Long idCurso,
            Long idMatricula
    ) {
        return MatriculaMapper.toResponse(
                buscarMatricula(idCurso, idMatricula)
        );
    }

    @Transactional
    public MatriculaResponse cadastrar(
            Long idCurso,
            MatriculaRequest request
    ) {
        Curso curso = buscarCurso(idCurso);

        Usuario aluno = usuarioRepository
                .findById(request.alunoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Aluno não encontrado."
                ));

        Matricula matricula = MatriculaMapper.toEntity(
                request,
                aluno,
                curso
        );

        return MatriculaMapper.toResponse(
                repository.save(matricula)
        );
    }

    @Transactional
    public MatriculaResponse atualizar(
            Long idCurso,
            Long idMatricula,
            MatriculaUpdateRequest request
    ) {
        Matricula matricula = buscarMatricula(
                idCurso,
                idMatricula
        );

        MatriculaMapper.toUpdate(matricula, request);

        return MatriculaMapper.toResponse(
                repository.save(matricula)
        );
    }

    @Transactional
    public void remover(
            Long idCurso,
            Long idMatricula
    ) {
        Matricula matricula = buscarMatricula(
                idCurso,
                idMatricula
        );

        if (enturmacaoRepository.existsByMatriculaId(idMatricula)) {
            throw new RegraDeNegocioException(
                    "A matrícula não pode ser removida enquanto possuir enturmações."
            );
        }

        repository.delete(matricula);
    }

    private Curso buscarCurso(Long idCurso) {

        return cursoRepository.findById(idCurso)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Curso não encontrado."
                ));
    }

    private Matricula buscarMatricula(
            Long idCurso,
            Long idMatricula
    ) {
        return repository
                .findByIdAndCursoId(idMatricula, idCurso)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Matrícula não encontrada neste curso."
                ));
    }

}
