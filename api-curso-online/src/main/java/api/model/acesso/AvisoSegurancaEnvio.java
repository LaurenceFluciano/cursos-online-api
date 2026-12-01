package api.model.acesso;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "aviso_seguranca_envio")
public class AvisoSegurancaEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "enviado_em", nullable = false)
    private Instant enviadoEm;

    protected AvisoSegurancaEnvio() { }

    public AvisoSegurancaEnvio(Usuario usuario, Instant enviadoEm) {
        this.usuario = usuario;
        this.enviadoEm = enviadoEm;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Instant getEnviadoEm() {
        return enviadoEm;
    }
}
