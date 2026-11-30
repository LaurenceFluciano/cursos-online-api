package api.service.acesso;

import api.mapper.acesso.RegistroPendenteMapper;
import api.model.acesso.RegistroPendente;
import api.repository.acesso.RegistroPendenteRepository;
import api.repository.identidade.UsuarioRepository;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RegistroPendenteService {

    private final RegistroPendenteRepository repository;
    private final UsuarioRepository usuarioRepository;

    public RegistroPendenteService(
            RegistroPendenteRepository repository,
            UsuarioRepository usuarioRepository
    ) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
    }

    public RegistroPendente buscarPorId(Long usuarioId) {
        return repository.findById(usuarioId).orElseThrow();
    }

    public boolean existe(Long usuarioId) {
        return repository.existsById(usuarioId);
        }

    @Transactional
    public RegistroPendente cadastrar(
            Long usuarioId,
            String senhaHash,
            String codigoHash,
            Instant expiraEm
    ) {
        return repository.save(
                RegistroPendenteMapper.toEntity(
                        usuarioRepository.findById(usuarioId).orElseThrow(),
                        senhaHash,
                        codigoHash,
                        expiraEm
                )
        );
    }

    @Transactional
    public RegistroPendente atualizar(
            Long usuarioId,
            String codigoHash,
            Instant expiraEm,
            Integer tentativas
    ) {
        RegistroPendente registro = repository
                .findById(usuarioId)
                .orElseThrow();

        return repository.save(
                RegistroPendenteMapper.toUpdate(
                        registro,
                        codigoHash,
                        expiraEm,
                        tentativas
                )
        );
    }

    @Transactional
    public void remover(Long usuarioId) {
        repository.deleteById(usuarioId);
    }
}