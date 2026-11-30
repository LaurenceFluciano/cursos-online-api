package api.model.acesso;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

import java.time.Instant;


@Entity
@Table(name = "registro_pendente")
public class RegistroPendente {

    @Id
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(name = "codigo_hash", nullable = false)
    private String codigoHash;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(nullable = false)
    private Integer tentativas = 0;

    protected RegistroPendente() { }

    public RegistroPendente(
            Usuario usuario,
            String senhaHash,
            String codigoHash,
            Instant expiraEm
    ) {
        this.setUsuario(usuario);
        this.setSenhaHash(senhaHash);
        this.setCodigoHash(codigoHash);
        this.setExpiraEm(expiraEm);
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public String getCodigoHash() {
        return codigoHash;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public Integer getTentativas() {
        return tentativas;
    }

    // Setters

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public void setCodigoHash(String codigoHash) {
        this.codigoHash = codigoHash;
    }

    public void setExpiraEm(Instant expiraEm) {
        this.expiraEm = expiraEm;
    }

    public void setTentativas(Integer tentativas) {
        this.tentativas = tentativas;
    }
}