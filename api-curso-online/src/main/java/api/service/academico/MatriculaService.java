package api.service.academico;

import api.dto.PageResponse;
import api.dto.academico.matricula.*;

import api.mapper.PageMapper;
import api.mapper.academico.MatriculaMapper;

import api.model.academico.Curso;
import api.model.academico.Matricula;
import api.model.identidade.Usuario;

import api.repository.academico.CursoRepository;
import api.repository.academico.MatriculaRepository;
import api.repository.identidade.UsuarioRepository;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class MatriculaService {

    private final MatriculaRepository repository;
    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;

    public MatriculaService(
            MatriculaRepository repository,
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.repository = repository;
        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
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

        repository.delete(matricula);
    }

    private Curso buscarCurso(Long idCurso) {

        return cursoRepository.findById(idCurso)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Curso não encontrado."
                ));
    }

    private Matricula buscarMatricula(
            Long idCurso,
            Long idMatricula
    ) {
        return repository
                .findByIdAndCursoId(idMatricula, idCurso)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Matrícula não encontrada neste curso."
                ));
    }

}