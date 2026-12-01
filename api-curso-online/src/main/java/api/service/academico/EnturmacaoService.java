package api.service.academico;

import api.dto.PageResponse;
import api.dto.academico.enturmacao.*;
import api.mapper.PageMapper;
import api.mapper.academico.EnturmacaoMapper;
import api.model.academico.*;
import api.model.identidade.Usuario;
import api.repository.academico.EnturmacaoRepository;
import api.repository.academico.GradeCursoRepository;
import api.repository.academico.MatriculaRepository;
import api.repository.academico.TurmaRepository;
import api.security.TurmaAuthorization;
import api.security.UsuarioAtual;
import api.service.RecursoNaoEncontradoException;
import api.service.RegraDeNegocioException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class EnturmacaoService {

    private final EnturmacaoRepository repository;
    private final MatriculaRepository matriculaRepository;
    private final TurmaRepository turmaRepository;
    private final GradeCursoRepository gradeCursoRepository;
    private final UsuarioAtual usuarioAtual;
    private final TurmaAuthorization authorization;

    public EnturmacaoService(
            EnturmacaoRepository repository,
            MatriculaRepository matriculaRepository,
            TurmaRepository turmaRepository,
            GradeCursoRepository gradeCursoRepository,
            UsuarioAtual usuarioAtual,
            TurmaAuthorization authorization
    ) {
        this.repository = repository;
        this.matriculaRepository = matriculaRepository;
        this.turmaRepository = turmaRepository;
        this.gradeCursoRepository = gradeCursoRepository;
        this.usuarioAtual = usuarioAtual;
        this.authorization = authorization;
    }

    public PageResponse<EnturmacaoResponse> listar(
            Long idTurma,
            Pageable pageable
    ) {
        Turma turma = buscarTurma(idTurma);
        authorization.exigirConsultaCompletaDosAlunos(
                turma,
                usuarioAtual.obter()
        );

        return PageMapper.toResponse(
                repository.findAllByTurmaId(idTurma, pageable)
                        .map(EnturmacaoMapper::toResponse)
        );
    }

    public PageResponse<TurmaColegaResponse> listarColegas(
            Long idTurma,
            Pageable pageable
    ) {
        Turma turma = buscarTurma(idTurma);
        Usuario aluno = usuarioAtual.obter();
        authorization.exigirAlunoDaTurma(turma, aluno);

        return PageMapper.toResponse(
                repository.findAllByTurmaIdAndMatricula_Aluno_IdNotAndStatusNot(
                                idTurma,
                                aluno.getId(),
                                EnumStatusEnturmacao.CANCELADO,
                                pageable
                        )
                        .map(enturmacao -> new TurmaColegaResponse(
                                enturmacao.getMatricula().getAluno().getNome()
                        ))
        );
    }

    public EnturmacaoResponse buscarPorId(
            Long idTurma,
            Long idEnturmacao
    ) {
        Enturmacao enturmacao = buscarEnturmacao(idTurma, idEnturmacao);
        authorization.exigirConsultaDaEnturmacao(
                enturmacao,
                usuarioAtual.obter()
        );
        return EnturmacaoMapper.toResponse(enturmacao);
    }

    @Transactional
    public EnturmacaoResponse cadastrar(
            Long idTurma,
            EnturmacaoRequest request
    ) {
        Turma turma = turmaRepository.buscarParaAlteracao(idTurma)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Turma não encontrada."
                ));
        authorization.exigirGestaoDaTurma(turma, usuarioAtual.obter());
        exigirPeriodoDeEnturmacao(turma);
        exigirVagaDisponivel(turma);

        Matricula matricula = matriculaRepository.findById(request.matriculaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Matrícula não encontrada."
                ));
        if (!gradeCursoRepository.existsByCursoIdAndDisciplinaId(
                matricula.getCurso().getId(),
                turma.getDisciplina().getId()
        )) {
            throw new RegraDeNegocioException(
                    "A disciplina da turma não integra a grade do curso da matrícula."
            );
        }
        if (repository.existsByMatriculaIdAndTurmaId(matricula.getId(), idTurma)) {
            throw new RegraDeNegocioException(
                    "O aluno já possui enturmação nesta turma."
            );
        }

        Enturmacao enturmacao = EnturmacaoMapper.toEntity(
                request,
                matricula,
                turma
        );
        return EnturmacaoMapper.toResponse(repository.save(enturmacao));
    }

    @Transactional
    public EnturmacaoResponse iniciar(
            Long idTurma,
            Long idEnturmacao
    ) {
        Enturmacao enturmacao = buscarParaAlteracao(idTurma, idEnturmacao);
        exigirTurmaEmAndamento(enturmacao.getTurma());

        if (enturmacao.getStatus() != EnumStatusEnturmacao.ENTURMADO) {
            throw new RegraDeNegocioException(
                    "Somente alunos enturmados podem iniciar a disciplina."
            );
        }

        enturmacao.iniciar();
        return EnturmacaoMapper.toResponse(repository.save(enturmacao));
    }

    @Transactional
    public List<EnturmacaoResponse> iniciarEmLote(
            Long idTurma,
            IniciarEnturmacoesRequest request
    ) {
        Turma turma = turmaRepository.buscarParaAlteracao(idTurma)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Turma não encontrada."
                ));
        authorization.exigirGestaoDaTurma(turma, usuarioAtual.obter());
        exigirTurmaEmAndamento(turma);

        List<Enturmacao> enturmacoes;
        List<Long> idsSolicitados = request.enturmacaoIds();
        if (idsSolicitados == null || idsSolicitados.isEmpty()) {
            enturmacoes = repository.bloquearEnturmadosPorTurmaEStatus(
                    idTurma,
                    EnumStatusEnturmacao.ENTURMADO
            );
        } else {
            Set<Long> idsUnicos = new LinkedHashSet<>(idsSolicitados);
            enturmacoes = repository.bloquearPorIdsETurma(idsUnicos, idTurma);
            if (enturmacoes.size() != idsUnicos.size()) {
                throw new RecursoNaoEncontradoException(
                        "Uma ou mais enturmações não foram encontradas nesta turma."
                );
            }
            if (enturmacoes.stream().anyMatch(
                    item -> item.getStatus() != EnumStatusEnturmacao.ENTURMADO
            )) {
                throw new RegraDeNegocioException(
                        "Todas as enturmações selecionadas precisam estar no status ENTURMADO."
                );
            }
        }

        enturmacoes.forEach(Enturmacao::iniciar);
        return repository.saveAll(enturmacoes).stream()
                .map(EnturmacaoMapper::toResponse)
                .toList();
    }

    @Transactional
    public EnturmacaoResponse aprovar(Long idTurma, Long idEnturmacao) {
        Enturmacao enturmacao = buscarParaAlteracao(idTurma, idEnturmacao);
        exigirPeriodoDeAvaliacao(enturmacao.getTurma());
        exigirStatusAtual(
                enturmacao,
                EnumStatusEnturmacao.CURSANDO,
                "Somente alunos cursando a disciplina podem ser aprovados."
        );
        enturmacao.aprovar();
        return EnturmacaoMapper.toResponse(repository.save(enturmacao));
    }

    @Transactional
    public EnturmacaoResponse reprovar(Long idTurma, Long idEnturmacao) {
        Enturmacao enturmacao = buscarParaAlteracao(idTurma, idEnturmacao);
        exigirPeriodoDeAvaliacao(enturmacao.getTurma());
        exigirStatusAtual(
                enturmacao,
                EnumStatusEnturmacao.CURSANDO,
                "Somente alunos cursando a disciplina podem ser reprovados."
        );
        enturmacao.reprovar();
        return EnturmacaoMapper.toResponse(repository.save(enturmacao));
    }

    @Transactional
    public EnturmacaoResponse afastar(Long idTurma, Long idEnturmacao) {
        Enturmacao enturmacao = buscarParaAlteracao(idTurma, idEnturmacao);
        exigirTurmaEmAndamento(enturmacao.getTurma());
        exigirStatusAtual(
                enturmacao,
                EnumStatusEnturmacao.CURSANDO,
                "Somente alunos cursando a disciplina podem ser afastados."
        );
        enturmacao.afastar();
        return EnturmacaoMapper.toResponse(repository.save(enturmacao));
    }

    @Transactional
    public EnturmacaoResponse retornar(Long idTurma, Long idEnturmacao) {
        Enturmacao enturmacao = buscarParaAlteracao(idTurma, idEnturmacao);
        exigirTurmaEmAndamento(enturmacao.getTurma());
        exigirStatusAtual(
                enturmacao,
                EnumStatusEnturmacao.AFASTADO,
                "Somente alunos afastados podem retornar à turma."
        );
        enturmacao.retornar();
        return EnturmacaoMapper.toResponse(repository.save(enturmacao));
    }

    @Transactional
    public EnturmacaoResponse cancelar(Long idTurma, Long idEnturmacao) {
        Enturmacao enturmacao = buscarParaAlteracao(idTurma, idEnturmacao);
        EnumStatusTurma statusTurma = enturmacao.getTurma().getStatus();

        if (statusTurma == EnumStatusTurma.FINALIZACAO
                || statusTurma == EnumStatusTurma.ENCERRADA) {
            throw new RegraDeNegocioException(
                    "Não é possível cancelar a enturmação de uma turma "
                    + "em finalização ou encerrada."
            );
        }

        EnumStatusEnturmacao status = enturmacao.getStatus();
        if (status != EnumStatusEnturmacao.ENTURMADO
                && status != EnumStatusEnturmacao.CURSANDO
                && status != EnumStatusEnturmacao.AFASTADO) {
            throw new RegraDeNegocioException(
                    "A situação acadêmica do aluno não permite o cancelamento da enturmação."
            );
        }

        enturmacao.cancelar();
        return EnturmacaoMapper.toResponse(repository.save(enturmacao));
    }

    @Transactional
    public void remover(Long idTurma, Long idEnturmacao) {
        Enturmacao enturmacao = buscarParaAlteracao(idTurma, idEnturmacao);
        EnumStatusTurma statusTurma = enturmacao.getTurma().getStatus();

        if (statusTurma != EnumStatusTurma.AGENDADA
                && statusTurma != EnumStatusTurma.PLANEJAMENTO) {
            throw new RegraDeNegocioException(
                    "A enturmação somente pode ser excluída antes do início das aulas."
            );
        }
        exigirStatusAtual(
                enturmacao,
                EnumStatusEnturmacao.ENTURMADO,
                "Somente enturmações de alunos que ainda não iniciaram "
                + "a disciplina podem ser excluídas."
        );

        repository.delete(enturmacao);
    }

    private Enturmacao buscarParaAlteracao(
            Long idTurma,
            Long idEnturmacao
    ) {
        Enturmacao enturmacao = buscarEnturmacao(idTurma, idEnturmacao);
        authorization.exigirGestaoDaTurma(
                enturmacao.getTurma(),
                usuarioAtual.obter()
        );
        return enturmacao;
    }

    private Turma buscarTurma(Long idTurma) {
        return turmaRepository.findById(idTurma)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Turma não encontrada."
                ));
    }

    private Enturmacao buscarEnturmacao(
            Long idTurma,
            Long idEnturmacao
    ) {
        return repository.findByIdAndTurmaId(idEnturmacao, idTurma)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Enturmação não encontrada nesta turma."
                ));
    }

    private void exigirTurmaEmAndamento(Turma turma) {
        if (turma.getStatus() != EnumStatusTurma.EM_ANDAMENTO) {
            throw new RegraDeNegocioException(
                    "A operação somente pode ocorrer enquanto as aulas estiverem em andamento."
            );
        }
    }

    private void exigirPeriodoDeAvaliacao(Turma turma) {
        EnumStatusTurma status = turma.getStatus();
        if (status != EnumStatusTurma.EM_ANDAMENTO
                && status != EnumStatusTurma.FINALIZACAO) {
            throw new RegraDeNegocioException(
                    "Os resultados acadêmicos somente podem ser registrados "
                    + "durante as aulas ou no período de finalização da turma."
            );
        }
    }

    private void exigirPeriodoDeEnturmacao(Turma turma) {
        EnumStatusTurma status = turma.getStatus();
        if (status != EnumStatusTurma.AGENDADA
                && status != EnumStatusTurma.EM_ANDAMENTO) {
            throw new RegraDeNegocioException(
                    "Uma turma somente pode receber novos alunos enquanto estiver "
                    + "agendada ou com as aulas em andamento."
            );
        }
    }

    private void exigirStatusAtual(
            Enturmacao enturmacao,
            EnumStatusEnturmacao statusEsperado,
            String mensagem
    ) {
        if (enturmacao.getStatus() != statusEsperado) {
            throw new RegraDeNegocioException(mensagem);
        }
    }

    private void exigirVagaDisponivel(Turma turma) {
        long vagasOcupadas = repository.countByTurmaIdAndStatusIn(
                turma.getId(),
                List.of(
                        EnumStatusEnturmacao.ENTURMADO,
                        EnumStatusEnturmacao.CURSANDO,
                        EnumStatusEnturmacao.AFASTADO
                )
        );
        if (vagasOcupadas >= turma.getVagas()) {
            throw new RegraDeNegocioException(
                    "A turma não possui vagas disponíveis."
            );
        }
    }
}
