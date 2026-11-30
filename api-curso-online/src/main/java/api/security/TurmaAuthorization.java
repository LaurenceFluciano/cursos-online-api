package api.security;

import api.model.academico.EnumStatusEnturmacao;
import api.model.academico.EnumStatusTurma;
import api.model.academico.Turma;
import api.model.academico.Enturmacao;
import api.model.acesso.Papel;
import api.model.identidade.Usuario;
import api.repository.academico.EnturmacaoRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class TurmaAuthorization {

    private final EnturmacaoRepository enturmacoes;

    public TurmaAuthorization(EnturmacaoRepository enturmacoes) {
        this.enturmacoes = enturmacoes;
    }

    public boolean admin(Usuario usuario) {
        return usuario.getPapeis().contains(Papel.ADMIN);
    }

    public boolean coordenador(Usuario usuario) {
        return usuario.getPapeis().contains(Papel.COORDENADOR);
    }

    public boolean alunoVinculado(Turma turma, Usuario usuario) {
        return usuario.getPapeis().contains(Papel.ALUNO)
                && enturmacoes.existsByTurmaIdAndMatricula_Aluno_IdAndStatusNot(
                        turma.getId(),
                        usuario.getId(),
                        EnumStatusEnturmacao.CANCELADO
                );
    }

    public boolean professorResponsavelNoPeriodoPermitido(
            Turma turma,
            Usuario usuario
    ) {
        if (!usuario.getPapeis().contains(Papel.PROFESSOR)
                || turma.getProfessor() == null
                || !turma.getProfessor().getId().equals(usuario.getId())) {
            return false;
        }

        EnumStatusTurma status = turma.getStatus();
        return status == EnumStatusTurma.PLANEJAMENTO
                || status == EnumStatusTurma.EM_ANDAMENTO;
    }

    public void exigirGestor(Usuario usuario) {
        if (!admin(usuario) && !coordenador(usuario)) {
            negar();
        }
    }

    public void exigirGestaoDaTurma(Turma turma, Usuario usuario) {
        if (admin(usuario)) {
            return;
        }

        if (!coordenador(usuario)
                || !turma.getDono().getId().equals(usuario.getId())) {
            negar();
        }
    }

    public void exigirConsulta(Turma turma, Usuario usuario) {
        if (admin(usuario)) {
            return;
        }

        if (coordenador(usuario)
                && turma.getDono().getId().equals(usuario.getId())) {
            return;
        }

        if (professorResponsavelNoPeriodoPermitido(turma, usuario)
                || alunoVinculado(turma, usuario)) {
            return;
        }

        negar();
    }

    public void exigirConsultaCompletaDosAlunos(Turma turma, Usuario usuario) {
        if (admin(usuario)) {
            return;
        }

        if (coordenador(usuario)
                && turma.getDono().getId().equals(usuario.getId())) {
            return;
        }

        if (professorResponsavelNoPeriodoPermitido(turma, usuario)) {
            return;
        }

        negar();
    }

    public void exigirAlunoDaTurma(Turma turma, Usuario usuario) {
        if (!alunoVinculado(turma, usuario)) {
            negar();
        }
    }

    public void exigirConsultaDaEnturmacao(
            Enturmacao enturmacao,
            Usuario usuario
    ) {
        Turma turma = enturmacao.getTurma();
        if (admin(usuario)
                || (coordenador(usuario)
                    && turma.getDono().getId().equals(usuario.getId()))
                || professorResponsavelNoPeriodoPermitido(turma, usuario)) {
            return;
        }

        boolean eOProprioAluno = usuario.getPapeis().contains(Papel.ALUNO)
                && enturmacao.getMatricula().getAluno().getId().equals(usuario.getId())
                && alunoVinculado(turma, usuario);
        if (!eOProprioAluno) {
            negar();
        }
    }

    private void negar() {
        throw new AccessDeniedException(
                "Você não possui permissão para consultar ou alterar esta turma."
        );
    }
}
