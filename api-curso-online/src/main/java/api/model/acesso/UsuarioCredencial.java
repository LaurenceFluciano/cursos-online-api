package api.model.acesso;

import java.time.Duration;
import java.time.Instant;

import api.model.identidade.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario_credencial")
public class UsuarioCredencial {
    @Id
    private Long id;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Column(name = "tentativas_falhas", nullable = false)
    private Integer tentativasFalhas = 0;

    @Column(name = "bloqueado_ate")
    private Instant bloqueadoAte;

    @Column(name = "versao_token", nullable = false)
    private Integer versaoToken = 0;

    protected UsuarioCredencial() 
    { }

    public UsuarioCredencial(Usuario usuario, String senhaHash)
    {
        this.setUsuario(usuario);
        this.setSenhaHash(senhaHash);
    }

    public Usuario getUsuario()
    {
        return this.usuario;
    }

    public String getSenhaHash()
    {
        return this.senhaHash;
    }

    public void setUsuario(Usuario usuario)
    {
        this.usuario = usuario;
    }

    public void setSenhaHash(String senhaHash)
    {
        this.senhaHash = senhaHash;
    }


    public boolean bloqueadoEm(Instant agora) {
        return bloqueadoAte != null
                && agora.isBefore(bloqueadoAte);
    }

    public void registrarFalha(
            int maxTentativas,
            Instant agora,
            Duration duracaoBloqueio
    ) {
        if (bloqueadoAte != null && !bloqueadoEm(agora)) {
            registrarSucesso();
        }

        this.tentativasFalhas++;

        if (tentativasFalhas >= maxTentativas) {
            this.bloqueadoAte = agora.plus(duracaoBloqueio);
        }
    }

    public void registrarSucesso() {
        this.tentativasFalhas = 0;
        this.bloqueadoAte = null;
    }

    public void alterarSenha(String senhaHash) {
        this.senhaHash = senhaHash;
        registrarSucesso();
        this.versaoToken++;
    }

    public Integer getVersaoToken() {
        return versaoToken;
    }

    public Integer getTentativasFalhas() {
        return tentativasFalhas;
    }

    public Instant getBloqueadoAte() {
        return bloqueadoAte;
    }
}