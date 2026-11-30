package api.security;

import api.model.identidade.Usuario;
import api.repository.identidade.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class UsuarioAtual {
    private final UsuarioRepository repository;
    public UsuarioAtual(UsuarioRepository repository) { this.repository = repository; }

    // Chamado dentro da transacao do service: os papeis LAZY sao lidos do banco.
    public Usuario obter() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new AccessDeniedException("Autenticacao necessaria.");
        }
        Long id;
        try { id = Long.valueOf(jwt.getSubject()); }
        catch (IllegalArgumentException e) { throw new AccessDeniedException("Identidade invalida."); }
        return repository.findById(id).orElseThrow(() -> new AccessDeniedException("Usuario indisponivel."));
    }
}
