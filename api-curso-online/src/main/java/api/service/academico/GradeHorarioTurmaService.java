package api.service.academico;

import api.dto.academico.horario.*;

import api.mapper.academico.GradeHorarioTurmaMapper;

import api.model.academico.GradeHorarioTurma;
import api.model.academico.Turma;
import api.model.identidade.Usuario;

import api.repository.academico.GradeHorarioTurmaRepository;
import api.repository.academico.TurmaRepository;

import api.service.RecursoNaoEncontradoException;
import api.service.RegraDeNegocioException;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GradeHorarioTurmaService {

    private final GradeHorarioTurmaRepository repository;
    private final TurmaRepository turmaRepository;
    private final EntityManager entityManager;

    public GradeHorarioTurmaService(
            GradeHorarioTurmaRepository repository,
            TurmaRepository turmaRepository,
            EntityManager entityManager
    ) {
        this.repository = repository;
        this.turmaRepository = turmaRepository;
        this.entityManager = entityManager;
    }

    public List<GradeHorarioTurmaResponse> listar(
            Long idTurma
    ) {
        buscarTurma(idTurma);

        return repository.findAllByTurmaId(idTurma)
                .stream()
                .sorted(
                        Comparator.comparing(
                                GradeHorarioTurma::getDiaSemana
                        ).thenComparing(
                                GradeHorarioTurma::getHoraInicio
                        )
                )
                .map(GradeHorarioTurmaMapper::toResponse)
                .toList();
    }

    public GradeHorarioTurmaResponse buscarPorId(
            Long idTurma,
            Long idHorario
    ) {
        buscarTurma(idTurma);

        return GradeHorarioTurmaMapper.toResponse(
                buscarHorario(idTurma, idHorario)
        );
    }

    @Transactional
    public GradeHorarioTurmaResponse cadastrar(
            Long idTurma,
            GradeHorarioTurmaRequest request
    ) {

        Turma turma = buscarTurmaParaAlteracao(idTurma);

        GradeHorarioTurma horario =
                GradeHorarioTurmaMapper.toEntity(
                        request,
                        turma
                );

        validarHorario(horario);

        return GradeHorarioTurmaMapper.toResponse(
                repository.save(horario)
        );
    }

    @Transactional
    public GradeHorarioTurmaResponse atualizar(
            Long idTurma,
            Long idHorario,
            GradeHorarioTurmaUpdateRequest request
    ) {

        buscarTurmaParaAlteracao(idTurma);

        GradeHorarioTurma horario = buscarHorario(
                idTurma,
                idHorario
        );

        /*
         * Validamos os valores resultantes antes de alterar
         * a entidade persistida.
         */

        DayOfWeek diaSemana =
                request.diaSemana() != null
                        ? request.diaSemana()
                        : horario.getDiaSemana();

        LocalTime horaInicio =
                request.horaInicio() != null
                        ? request.horaInicio()
                        : horario.getHoraInicio();

        LocalTime horaFim =
                request.horaFim() != null
                        ? request.horaFim()
                        : horario.getHoraFim();

        validarHorario(
                horario.getTurma(),
                diaSemana,
                horaInicio,
                horaFim,
                horario.getId()
        );

        return GradeHorarioTurmaMapper.toResponse(
                repository.save(
                        GradeHorarioTurmaMapper.toUpdate(
                                horario,
                                request
                        )
                )
        );
    }

    @Transactional
    public void remover(
            Long idTurma,
            Long idHorario
    ) {

        buscarTurmaParaAlteracao(idTurma);

        repository.delete(
                buscarHorario(idTurma, idHorario)
        );
    }

    // Validações

    private void validarHorario(
            GradeHorarioTurma horario
    ) {
        validarHorario(
                horario.getTurma(),
                horario.getDiaSemana(),
                horario.getHoraInicio(),
                horario.getHoraFim(),
                horario.getId()
        );
    }

    private void validarHorario(
            Turma turma,
            DayOfWeek diaSemana,
            LocalTime horaInicio,
            LocalTime horaFim,
            Long ignorarId
    ) {

        exigirHorarioPadronizado(horaInicio);
        exigirHorarioPadronizado(horaFim);

        exigirIntervaloValido(
                horaInicio,
                horaFim
        );

        exigirAusenciaDeSobreposicao(
                turma,
                diaSemana,
                horaInicio,
                horaFim,
                ignorarId
        );

        exigirDisponibilidadeProfessor(
                turma,
                diaSemana,
                horaInicio,
                horaFim
        );
    }

    // RN-09

    private void exigirHorarioPadronizado(
            LocalTime horario
    ) {

        if (horario.getMinute() % 5 != 0
                || horario.getSecond() != 0
                || horario.getNano() != 0) {

            throw new RegraDeNegocioException(
                    "Os horários devem respeitar "
                    + "intervalos de cinco minutos."
            );
        }
    }

    // RN-10

    private void exigirIntervaloValido(
            LocalTime horaInicio,
            LocalTime horaFim
    ) {

        if (!horaFim.isAfter(horaInicio)) {

            throw new RegraDeNegocioException(
                    "O horário final deve ser "
                    + "posterior ao horário inicial."
            );
        }
    }

    // RN-11

    private void exigirAusenciaDeSobreposicao(
            Turma turma,
            DayOfWeek diaSemana,
            LocalTime horaInicio,
            LocalTime horaFim,
            Long ignorarId
    ) {

        long quantidade = repository.contarSobreposicoes(
                turma.getId(),
                diaSemana,
                horaInicio,
                horaFim,
                ignorarId
        );

        if (quantidade > 0) {

            throw new RegraDeNegocioException(
                    "O horário informado apresenta "
                    + "sobreposição com outro horário da turma."
            );
        }
    }

    // RN-12

    private void exigirDisponibilidadeProfessor(
            Turma turma,
            DayOfWeek diaSemana,
            LocalTime horaInicio,
            LocalTime horaFim
    ) {

        Usuario professor = turma.getProfessor();

        if (professor == null) {
            return;
        }

        /*
         * Serializa as validações de horários realizadas
         * para o mesmo professor.
         */
        entityManager.lock(
                professor,
                LockModeType.PESSIMISTIC_WRITE
        );

        List<GradeHorarioTurma> conflitos =
                repository.buscarPossiveisConflitosProfessor(
                        professor.getId(),
                        turma.getId(),
                        diaSemana,
                        horaInicio,
                        horaFim,
                        turma.getDataInicioAulas(),
                        turma.getDataFimAulas()
                );

        for (GradeHorarioTurma horario : conflitos) {

            Turma outraTurma = horario.getTurma();

            if (possuiDiaLetivoEmComum(
                    turma,
                    outraTurma,
                    diaSemana
            )) {

                throw new RegraDeNegocioException(
                        "O professor possui um conflito de horário "
                        + "com a turma: "
                        + outraTurma.getNome()
                );
            }
        }
    }

    private boolean possuiDiaLetivoEmComum(
            Turma primeira,
            Turma segunda,
            DayOfWeek diaSemana
    ) {

        LocalDate inicio =
                primeira.getDataInicioAulas()
                        .isAfter(segunda.getDataInicioAulas())
                        ? primeira.getDataInicioAulas()
                        : segunda.getDataInicioAulas();

        LocalDate fim =
                primeira.getDataFimAulas()
                        .isBefore(segunda.getDataFimAulas())
                        ? primeira.getDataFimAulas()
                        : segunda.getDataFimAulas();

        if (inicio.isAfter(fim)) {
            return false;
        }

        LocalDate primeiraOcorrencia = inicio.with(
                TemporalAdjusters.nextOrSame(diaSemana)
        );

        return !primeiraOcorrencia.isAfter(fim);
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

    private GradeHorarioTurma buscarHorario(
            Long idTurma,
            Long idHorario
    ) {

        return repository.findByIdAndTurmaId(
                idHorario,
                idTurma
        ).orElseThrow(() ->
                new RecursoNaoEncontradoException(
                        "Horário não encontrado nesta turma."
                )
        );
    }
}