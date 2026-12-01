package api.service.acesso;

import api.mapper.acesso.OperacaoPendenteMapper;
import api.model.acesso.OperacaoPendente;
import api.model.acesso.TipoOperacao;
import api.model.identidade.Usuario;
import api.repository.acesso.OperacaoPendenteRepository;
import api.repository.identidade.UsuarioRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OperacaoPendenteService {

    private final OperacaoPendenteRepository repository;
    private final UsuarioRepository usuarioRepository;

    public OperacaoPendenteService(
            OperacaoPendenteRepository repository,
            UsuarioRepository usuarioRepository
    ) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Optional<OperacaoPendente> buscarAtivaPorUsuarioId(
            Long usuarioId,
            TipoOperacao tipoOperacao
    ) {
        bloquearUsuario(usuarioId);
        return repository
                .buscarAtivaParaAtualizacao(usuarioId, tipoOperacao);
    }

    public boolean existe(Long usuarioId, TipoOperacao tipoOperacao) {
        return repository.existsByUsuarioIdAndTipoOperacaoAndConcluidoEmIsNull(
                usuarioId,
                tipoOperacao
        );
    }

    @Transactional
    public boolean cadastrarOuAtualizarCodigo(
            Usuario usuario,
            TipoOperacao tipoOperacao,
            String senhaHash,
            String codigoHash,
            Instant expiraEm,
            Instant agora,
            int maxEnvios,
            Duration janelaEnvios,
            Duration intervaloMinimo
    ) {
        if (maxEnvios < 1) {
            return false;
        }

        bloquearUsuario(usuario.getId());
        OperacaoPendente operacao = repository
                .buscarAtivaParaAtualizacao(usuario.getId(), tipoOperacao)
                .orElse(null);

        if (operacao == null) {
            operacao = OperacaoPendenteMapper.toEntity(
                    usuario,
                    tipoOperacao,
                    senhaHash,
                    codigoHash,
                    expiraEm
            );
            operacao.setTentativasDesde(agora);
            operacao.setEnviosCodigo(1);
            operacao.setEnviosDesde(agora);
            operacao.setUltimoEnvioEm(agora);
            repository.save(operacao);
            return true;
        }

        if (!operacao.podeEnviarCodigo(
                agora,
                intervaloMinimo,
                janelaEnvios,
                maxEnvios
        )) {
            return false;
        }

        if (senhaHash != null) {
            operacao.setSenhaHash(senhaHash);
        }
        operacao.setCodigoHash(codigoHash);
        operacao.setExpiraEm(expiraEm);
        operacao.registrarEnvioCodigo(agora, janelaEnvios);
        repository.save(operacao);
        return true;
    }

    @Transactional
    public void cadastrarOuAtualizarCodigoSemLimite(
            Usuario usuario,
            TipoOperacao tipoOperacao,
            String senhaHash,
            String codigoHash,
            Instant expiraEm,
            Instant agora
    ) {
        bloquearUsuario(usuario.getId());
        OperacaoPendente operacao = repository
                .buscarAtivaParaAtualizacao(usuario.getId(), tipoOperacao)
                .orElse(null);

        if (operacao == null) {
            operacao = OperacaoPendenteMapper.toEntity(
                    usuario,
                    tipoOperacao,
                    senhaHash,
                    codigoHash,
                    expiraEm
            );
            operacao.setTentativasDesde(agora);
            operacao.setEnviosCodigo(1);
            operacao.setEnviosDesde(agora);
            operacao.setUltimoEnvioEm(agora);
        } else {
            operacao.setSenhaHash(senhaHash);
            operacao.setCodigoHash(codigoHash);
            operacao.setExpiraEm(expiraEm);
            operacao.setTentativas(0);
            operacao.setTentativasDesde(agora);
        }
        repository.save(operacao);
    }

    private void bloquearUsuario(Long usuarioId) {
        usuarioRepository.buscarPorIdParaAtualizacao(usuarioId)
                .orElseThrow(() -> new IllegalStateException(
                        "Usuario associado a operacao nao existe."
                ));
    }

    @Transactional
    public void salvar(OperacaoPendente operacao) {
        repository.save(operacao);
    }

    @Transactional
    public void concluir(OperacaoPendente operacao, Instant concluidoEm) {
        operacao.concluir(concluidoEm);
        repository.save(operacao);
    }
}