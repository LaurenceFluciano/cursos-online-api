package api.service.academico;

import api.dto.academico.planejamento.*;

import api.mapper.academico.PlanejamentoMapper;

import api.model.academico.EnumStatusTurma;
import api.model.academico.Planejamento;
import api.model.academico.Turma;
import api.model.identidade.Usuario;

import api.repository.academico.PlanejamentoRepository;
import api.repository.academico.TurmaRepository;

import api.security.UsuarioAtual;

import api.service.RecursoNaoEncontradoException;
import api.service.RegraDeNegocioException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PlanejamentoService {

    private final PlanejamentoRepository repository;
    private final TurmaRepository turmaRepository;
    private final UsuarioAtual usuarioAtual;

    public PlanejamentoService(
            PlanejamentoRepository repository,
            TurmaRepository turmaRepository,
            UsuarioAtual usuarioAtual
    ) {
        this.repository = repository;
        this.turmaRepository = turmaRepository;
        this.usuarioAtual = usuarioAtual;
    }

    public PlanejamentoResponse buscar(Long idTurma) {

        Turma turma = buscarTurma(idTurma);

        exigirVisualizacao(turma);

        Planejamento planejamento = buscarPlanejamento(
                idTurma
        );

        return PlanejamentoMapper.toResponse(
                planejamento
        );
    }

    @Transactional
    public PlanejamentoResponse cadastrar(
            Long idTurma,
            PlanejamentoRequest request
    ) {
        Turma turma = buscarTurmaParaAlteracao(
                idTurma
        );

        exigirProfessorResponsavel(turma);
        exigirPeriodoDePlanejamento(turma);

        if (repository.existsByTurmaId(idTurma)) {
            throw new RegraDeNegocioException(
                    "A turma já possui um planejamento acadêmico."
            );
        }

        Planejamento planejamento =
                PlanejamentoMapper.toEntity(
                        request,
                        turma
                );

        return PlanejamentoMapper.toResponse(
                repository.save(planejamento)
        );
    }

    @Transactional
    public PlanejamentoResponse atualizar(
            Long idTurma,
            PlanejamentoUpdateRequest request
    ) {
        Turma turma = buscarTurmaParaAlteracao(
                idTurma
        );

        exigirProfessorResponsavel(turma);
        exigirPeriodoDePlanejamento(turma);

        Planejamento planejamento = buscarPlanejamento(
                idTurma
        );

        return PlanejamentoMapper.toResponse(
                repository.save(
                        PlanejamentoMapper.toUpdate(
                                planejamento,
                                request
                        )
                )
        );
    }



    // Métodos auxiliares

    private Turma buscarTurma(Long idTurma) {

        return turmaRepository.findById(idTurma)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Turma não encontrada."
                        )
                );
    }

    private Turma buscarTurmaParaAlteracao(
            Long idTurma
    ) {
        return turmaRepository.buscarParaAlteracao(idTurma)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Turma não encontrada."
                        )
                );
    }

    private Planejamento buscarPlanejamento(
            Long idTurma
    ) {
        return repository.findByTurmaId(idTurma)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "A turma não possui um planejamento acadêmico."
                        )
                );
    }

    private boolean possuiPapel(
            Usuario usuario,
            String papel
    ) {
        return usuario.getPapeis()
                .stream()
                .anyMatch(p -> p.name().equals(papel));
    }

    private boolean professorResponsavel(
            Turma turma,
            Usuario usuario
    ) {
        return possuiPapel(usuario, "PROFESSOR")
                && turma.getProfessor() != null
                && turma.getProfessor().getId()
                        .equals(usuario.getId());
    }

    private void exigirProfessorResponsavel(
            Turma turma
    ) {
        Usuario usuario = usuarioAtual.obter();

        if (!professorResponsavel(turma, usuario)) {
            throw new AccessDeniedException(
                    "Somente o professor responsável pela turma "
                    + "pode gerenciar seu planejamento acadêmico."
            );
        }
    }

    private void exigirPeriodoDePlanejamento(Turma turma) {

        EnumStatusTurma status = turma.getStatus();

        if (status != EnumStatusTurma.PLANEJAMENTO
                && status != EnumStatusTurma.EM_ANDAMENTO) {

            throw new RegraDeNegocioException(
                    "O planejamento acadêmico somente pode ser "
                    + "gerenciado durante o período de planejamento "
                    + "ou de execução das aulas."
            );
        }
    }

    private void exigirVisualizacao(Turma turma) {

        Usuario usuario = usuarioAtual.obter();

        if (possuiPapel(usuario, "ADMIN")) {
            return;
        }

        if (professorResponsavel(turma, usuario)) {
            return;
        }

        throw new AccessDeniedException(
                "Você não possui acesso ao planejamento desta turma."
        );
    }
}