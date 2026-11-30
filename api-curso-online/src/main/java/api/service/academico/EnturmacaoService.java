package api.service.academico;

import api.dto.PageResponse;
import api.dto.academico.enturmacao.*;

import api.mapper.PageMapper;
import api.mapper.academico.EnturmacaoMapper;

import api.model.academico.Enturmacao;
import api.model.academico.EnumStatusEnturmacao;
import api.model.academico.EnumStatusTurma;
import api.model.academico.Matricula;
import api.model.academico.Turma;

import api.repository.academico.EnturmacaoRepository;
import api.repository.academico.MatriculaRepository;
import api.repository.academico.TurmaRepository;
import api.service.RegraDeNegocioException;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class EnturmacaoService {

        private final EnturmacaoRepository repository;
        private final MatriculaRepository matriculaRepository;
        private final TurmaRepository turmaRepository;

        public EnturmacaoService(
                EnturmacaoRepository repository,
                MatriculaRepository matriculaRepository,
                TurmaRepository turmaRepository
        ) {
                this.repository = repository;
                this.matriculaRepository = matriculaRepository;
                this.turmaRepository = turmaRepository;
        }

        public PageResponse<EnturmacaoResponse> listar(
                Long idTurma,
                Pageable pageable
        ) {

                buscarTurma(idTurma);

                return PageMapper.toResponse(
                        repository.findAllByTurmaId(idTurma, pageable)
                                .map(EnturmacaoMapper::toResponse)
                );
        }

        public EnturmacaoResponse buscarPorId(
                Long idTurma,
                Long idEnturmacao
        ) {

                return EnturmacaoMapper.toResponse(
                        buscarEnturmacao(idTurma, idEnturmacao)
                );
        }

        @Transactional
        public EnturmacaoResponse cadastrar(
                Long idTurma,
                EnturmacaoRequest request
        ) {

                Turma turma = turmaRepository.buscarParaAlteracao(idTurma)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Turma não encontrada."
                        ));

                exigirPeriodoDeEnturmacao(turma);
                exigirVagaDisponivel(turma);

                Matricula matricula = matriculaRepository
                        .findById(request.matriculaId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Matrícula não encontrada."
                        ));

                Enturmacao enturmacao = EnturmacaoMapper.toEntity(
                        request,
                        matricula,
                        turma
                );

                return EnturmacaoMapper.toResponse(
                        repository.save(enturmacao)
        );
}

        @Transactional
        public EnturmacaoResponse iniciar(
                Long idTurma,
                Long idEnturmacao
        ) {

                Enturmacao enturmacao = buscarEnturmacao(
                        idTurma,
                        idEnturmacao
                );

                Turma turma = enturmacao.getTurma();

                if (turma.getStatus() != EnumStatusTurma.EM_ANDAMENTO) {
                        throw new RegraDeNegocioException(
                                "O aluno somente pode iniciar a disciplina "
                                + "quando as aulas estiverem em andamento."
                        );
                }

                if (enturmacao.getStatus() != EnumStatusEnturmacao.ENTURMADO) {
                        throw new RegraDeNegocioException(
                                "Somente alunos enturmados podem iniciar a disciplina."
                        );
                }

                enturmacao.iniciar();

                return EnturmacaoMapper.toResponse(
                        repository.save(enturmacao)
                );
        }

        @Transactional
        public EnturmacaoResponse aprovar(
                Long idTurma,
                Long idEnturmacao
        ) {


                Enturmacao enturmacao = buscarEnturmacao(
                        idTurma,
                        idEnturmacao
                );

                exigirPeriodoDeAvaliacao(
                        enturmacao.getTurma()
                );

                if (enturmacao.getStatus() != EnumStatusEnturmacao.CURSANDO) {
                        throw new RegraDeNegocioException(
                                "Somente alunos cursando a disciplina podem ser aprovados."
                        );
                }

                enturmacao.aprovar();

                return EnturmacaoMapper.toResponse(
                        repository.save(enturmacao)
                );
        }

        @Transactional
        public EnturmacaoResponse reprovar(
                Long idTurma,
                Long idEnturmacao
        ) {

                Enturmacao enturmacao = buscarEnturmacao(
                        idTurma,
                        idEnturmacao
                );

                exigirPeriodoDeAvaliacao(
                        enturmacao.getTurma()
                );

                if (enturmacao.getStatus() != EnumStatusEnturmacao.CURSANDO) {
                        throw new RegraDeNegocioException(
                                "Somente alunos cursando a disciplina podem ser reprovados."
                        );
                }

                enturmacao.reprovar();

                return EnturmacaoMapper.toResponse(
                        repository.save(enturmacao)
                );
        }


        @Transactional
        public EnturmacaoResponse afastar(
                Long idTurma,
                Long idEnturmacao
        ) {

                Enturmacao enturmacao = buscarEnturmacao(
                        idTurma,
                        idEnturmacao
                );

                if (enturmacao.getTurma().getStatus() != EnumStatusTurma.EM_ANDAMENTO) {
                        throw new RegraDeNegocioException(
                                "O afastamento somente pode ocorrer "
                                + "durante o período de aulas."
                        );
                }

                if (enturmacao.getStatus() != EnumStatusEnturmacao.CURSANDO) {
                        throw new RegraDeNegocioException(
                                "Somente alunos cursando a disciplina podem ser afastados."
                        );
                }

                enturmacao.afastar();

                return EnturmacaoMapper.toResponse(
                        repository.save(enturmacao)
                );
        }


        @Transactional
        public EnturmacaoResponse retornar(
                Long idTurma,
                Long idEnturmacao
        ) {

                Enturmacao enturmacao = buscarEnturmacao(
                        idTurma,
                        idEnturmacao
                );

                if (enturmacao.getTurma().getStatus() != EnumStatusTurma.EM_ANDAMENTO) {
                        throw new RegraDeNegocioException(
                                "O aluno somente pode retornar enquanto "
                                + "as aulas estiverem em andamento."
                        );
                }

                if (enturmacao.getStatus() != EnumStatusEnturmacao.AFASTADO) {
                        throw new RegraDeNegocioException(
                                "Somente alunos afastados podem retornar à turma."
                        );
                }

                enturmacao.retornar();

                return EnturmacaoMapper.toResponse(
                        repository.save(enturmacao)
                );
        }

        @Transactional
        public EnturmacaoResponse cancelar(
                Long idTurma,
                Long idEnturmacao
        ) {
                Enturmacao enturmacao = buscarEnturmacao(
                        idTurma,
                        idEnturmacao
                );

                EnumStatusTurma statusTurma =
                        enturmacao.getTurma().getStatus();

                if (
                        statusTurma == EnumStatusTurma.FINALIZACAO ||
                        statusTurma == EnumStatusTurma.ENCERRADA
                ) {
                        throw new RegraDeNegocioException(
                                "Não é possível cancelar a enturmação "
                                + "de uma turma em finalização ou encerrada."
                        );
                }

                EnumStatusEnturmacao status = enturmacao.getStatus();

                if (
                        status != EnumStatusEnturmacao.ENTURMADO &&
                        status != EnumStatusEnturmacao.CURSANDO &&
                        status != EnumStatusEnturmacao.AFASTADO
                ) {
                        throw new RegraDeNegocioException(
                                "A situação acadêmica do aluno não permite "
                                + "o cancelamento da enturmação."
                        );
                }

                enturmacao.cancelar();

                return EnturmacaoMapper.toResponse(
                        repository.save(enturmacao)
                );
        }

        @Transactional
        public void remover(
                Long idTurma,
                Long idEnturmacao
        ) {
                Enturmacao enturmacao = buscarEnturmacao(
                        idTurma,
                        idEnturmacao
                );

                EnumStatusTurma statusTurma =
                        enturmacao.getTurma().getStatus();

                if (
                        statusTurma != EnumStatusTurma.AGENDADA &&
                        statusTurma != EnumStatusTurma.PLANEJAMENTO
                ) {
                        throw new RegraDeNegocioException(
                                "A enturmação somente pode ser excluída "
                                + "antes do início das aulas."
                        );
                }

                if (enturmacao.getStatus() != EnumStatusEnturmacao.ENTURMADO) {
                        throw new RegraDeNegocioException(
                                "Somente enturmações de alunos que ainda não "
                                + "iniciaram a disciplina podem ser excluídas."
                        );
                }

                repository.delete(enturmacao);
        }

        private Turma buscarTurma(Long idTurma) {

                return turmaRepository.findById(idTurma)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Turma não encontrada."
                        ));
        }

        private Enturmacao buscarEnturmacao(
                Long idTurma,
                Long idEnturmacao
        ) {
                return repository
                        .findByIdAndTurmaId(idEnturmacao, idTurma)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Enturmação não encontrada nesta turma."
                        ));
        }

        private void exigirPeriodoDeAvaliacao(Turma turma) {

                EnumStatusTurma status = turma.getStatus();

                if (
                        status != EnumStatusTurma.EM_ANDAMENTO &&
                        status != EnumStatusTurma.FINALIZACAO
                ) {
                        throw new RegraDeNegocioException(
                                "Os resultados acadêmicos somente podem ser registrados "
                                + "durante as aulas ou no período de finalização da turma."
                        );
                }
        }

        private void exigirPeriodoDeEnturmacao(Turma turma) {
                EnumStatusTurma status = turma.getStatus();

                if (
                        status != EnumStatusTurma.AGENDADA &&
                        status != EnumStatusTurma.EM_ANDAMENTO
                ) {
                        throw new RegraDeNegocioException(
                                "Uma turma somente pode receber novos alunos "
                                + "enquanto estiver agendada ou com as aulas "
                                + "em andamento."
                        );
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