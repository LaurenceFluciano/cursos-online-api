package api.mapper.academico;

import api.dto.academico.turma.*;

import api.model.academico.Disciplina;
import api.model.academico.Turma;
import api.model.identidade.Usuario;

public final class TurmaMapper {

    private TurmaMapper() { }

    public static Turma toEntity(
            TurmaRequest request,
            Disciplina disciplina,
            Usuario dono
    ) {
        return new Turma(
                request.nome(),
                disciplina,
                request.modalidade(),
                request.periodoLetivo(),
                request.tipoPeriodo(),
                request.turno(),
                dono,
                request.dataInicio(),
                request.dataInicioAulas(),
                request.dataFimAulas(),
                request.dataFim(),
                request.cargaHoraria(),
                request.vagas()
        );
    }

    public static void toUpdate(
            Turma turma,
            TurmaUpdateRequest request,
            Disciplina disciplina
    ) {
        if (request.nome() != null) {
            turma.setNome(request.nome());
        }

        if (disciplina != null) {
            turma.setDisciplina(disciplina);
        }

        if (request.modalidade() != null) {
            turma.setModalidade(request.modalidade());
        }

        if (request.periodoLetivo() != null) {
            turma.setPeriodoLetivo(request.periodoLetivo());
        }

        if (request.tipoPeriodo() != null) {
            turma.setTipoPeriodo(request.tipoPeriodo());
        }

        if (request.turno() != null) {
            turma.setTurno(request.turno());
        }

        if (request.dataInicio() != null) {
            turma.setDataInicio(request.dataInicio());
        }

        if (request.dataInicioAulas() != null) {
            turma.setDataInicioAulas(
                    request.dataInicioAulas()
            );
        }

        if (request.dataFimAulas() != null) {
            turma.setDataFimAulas(
                    request.dataFimAulas()
            );
        }

        if (request.dataFim() != null) {
            turma.setDataFim(request.dataFim());
        }

        if (request.cargaHoraria() != null) {
            turma.setCargaHoraria(
                    request.cargaHoraria()
            );
        }

        if (request.vagas() != null) {
            turma.setVagas(request.vagas());
        }
    }

    public static TurmaResponse toResponse(Turma turma) {

        return new TurmaResponse(
                turma.getId(),
                turma.getNome(),

                new TurmaDisciplinaResponse(
                        turma.getDisciplina().getId(),
                        turma.getDisciplina().getNome()
                ),

                toProfessorResponse(
                        turma.getProfessor()
                ),

                new TurmaDonoResponse(
                        turma.getDono().getId(),
                        turma.getDono().getNome()
                ),

                turma.getModalidade(),
                turma.getPeriodoLetivo(),
                turma.getTipoPeriodo(),
                turma.getTurno(),

                turma.getDataInicio(),
                turma.getDataInicioAulas(),
                turma.getDataFimAulas(),
                turma.getDataFim(),

                turma.getCargaHoraria(),
                turma.getVagas(),

                turma.getStatus()
        );
    }

    private static TurmaProfessorResponse toProfessorResponse(
            Usuario professor
    ) {
        if (professor == null) {
            return null;
        }

        return new TurmaProfessorResponse(
                professor.getId(),
                professor.getNome()
        );
    }
}