package api.service.identidade;

import api.dto.PageResponse;
import api.dto.identidade.*;
import api.mapper.PageMapper;
import api.mapper.identidade.UsuarioMapper;
import api.model.acesso.UsuarioCredencial;
import api.model.identidade.Usuario;
import api.repository.identidade.UsuarioRepository;
import api.repository.acesso.UsuarioCredencialRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioCredencialRepository credencialRepository;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          UsuarioCredencialRepository credencialRepository) {
        this.usuarioRepository = usuarioRepository;
        this.credencialRepository = credencialRepository;
    }

    public PageResponse<UsuarioResponse> listar(Pageable pageable) {
        return PageMapper.toResponse(
                usuarioRepository.findAll(pageable)
                        .map(this::toResponse)
        );
    }
    public UsuarioResponse buscarPorId(Long id) {
        return toResponse(usuarioRepository.findById(id).orElseThrow());
    }

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest request) {
        Usuario usuario = usuarioRepository.save(UsuarioMapper.toEntity(request));
        return toResponse(usuario);
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioUpdateRequest request) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow();
        return toResponse(usuarioRepository.save(UsuarioMapper.toUpdate(usuario, request)));
    }

    @Transactional
    public void remover(Long id) {
        usuarioRepository.deleteById(id);
    }

    private UsuarioResponse toResponse(Usuario usuario) {
        return UsuarioMapper.toResponse(usuario,
                credencialRepository.existsById(usuario.getId()));
    }
}
