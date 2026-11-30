package api.service.acesso;

import api.model.acesso.UsuarioCredencial;
import api.repository.acesso.UsuarioCredencialRepository;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioCredencialService {

    private final UsuarioCredencialRepository repository;

    public UsuarioCredencialService(UsuarioCredencialRepository repository) {
        this.repository = repository;
    }

    public UsuarioCredencial buscarPorId(Long usuarioId) {
        return repository.findById(usuarioId).orElseThrow();
    }

    public boolean existe(Long usuarioId) {
        return repository.existsById(usuarioId);
    }

    @Transactional
    Optional<UsuarioCredencial> buscarParaAutenticacao(
            Long usuarioId
    ) {
        return repository.buscarParaAutenticacao(usuarioId);
    }

    // Uso interno: somente com credencial produzida apos verificacao de email.
    @Transactional
    public UsuarioCredencial salvar(UsuarioCredencial credencial) {
        return repository.save(credencial);
    }

    @Transactional
    public void remover(Long usuarioId) {
        repository.deleteById(usuarioId);
    }
}
