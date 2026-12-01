package api.model.acesso;

import java.time.Instant;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

@Entity
@Table(name = "usuario_totp")
public class UsuarioTotp {

    @Id
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "segredo_criptografado", nullable = false)
    private String segredoCriptografado;

    @Column(name = "ultimo_passo")
    private Long ultimoPasso;

    @Column(name = "configurado_em", nullable = false)
    private Instant configuradoEm;

    @Column(name = "ativado_em")
    private Instant ativadoEm;

    protected UsuarioTotp() { }

    public UsuarioTotp(
            Usuario usuario,
            String segredoCriptografado,
            Instant configuradoEm
    ) {
        this.usuario = usuario;
        preparar(segredoCriptografado, configuradoEm);
    }

    public void preparar(
            String segredoCriptografado,
            Instant agora
    ) {
        this.segredoCriptografado = segredoCriptografado;
        this.configuradoEm = agora;
        this.ativadoEm = null;
        this.ultimoPasso = null;
    }

    public void ativar(Instant agora) {
        this.ativadoEm = agora;
    }

    public boolean isAtivo() {
        return ativadoEm != null;
    }

    public boolean passoJaUtilizado(long passo) {
        return ultimoPasso != null
                && passo <= ultimoPasso;
    }

    public void registrarPasso(long passo) {
        this.ultimoPasso = passo;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getSegredoCriptografado() {
        return segredoCriptografado;
    }

    public Long getUltimoPasso() {
        return ultimoPasso;
    }

    public Instant getConfiguradoEm() {
        return configuradoEm;
    }

    public Instant getAtivadoEm() {
        return ativadoEm;
    }
}