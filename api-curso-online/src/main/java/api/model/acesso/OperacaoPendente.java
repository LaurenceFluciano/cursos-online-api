package api.model.acesso;

import api.model.identidade.Usuario;
import jakarta.persistence.*;

import java.time.Duration;
import java.time.Instant;


@Entity
@Table(name = "operacao_pendente")
public class OperacaoPendente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_operacao", nullable = false)
    private TipoOperacao tipoOperacao;

    @Column(name = "senha_hash")
    private String senhaHash;

    @Column(name = "codigo_hash")
    private String codigoHash;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(nullable = false)
    private Integer tentativas = 0;

    @Column(name = "tentativas_desde")
    private Instant tentativasDesde;

    @Column(name = "envios_codigo", nullable = false)
    private Integer enviosCodigo = 0;

    @Column(name = "envios_desde")
    private Instant enviosDesde;

    @Column(name = "ultimo_envio_em")
    private Instant ultimoEnvioEm;

    @Column(name = "concluido_em")
    private Instant concluidoEm;

    protected OperacaoPendente() { }

    public OperacaoPendente(
            Usuario usuario,
            TipoOperacao tipoOperacao,
            String senhaHash,
            String codigoHash,
            Instant expiraEm
    ) {
        this.setUsuario(usuario);
        this.setTipoOperacao(tipoOperacao);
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

    public TipoOperacao getTipoOperacao() {
        return tipoOperacao;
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

    public Instant getTentativasDesde() {
        return tentativasDesde;
    }

    public Integer getEnviosCodigo() {
        return enviosCodigo;
    }

    public Instant getEnviosDesde() {
        return enviosDesde;
    }

    public Instant getUltimoEnvioEm() {
        return ultimoEnvioEm;
    }

    public Instant getConcluidoEm() {
        return concluidoEm;
    }

    // Setters

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public void setTipoOperacao(TipoOperacao tipoOperacao) {
        this.tipoOperacao = tipoOperacao;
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

    public void setTentativasDesde(Instant tentativasDesde) {
        this.tentativasDesde = tentativasDesde;
    }

    public void setEnviosCodigo(Integer enviosCodigo) {
        this.enviosCodigo = enviosCodigo;
    }

    public void setEnviosDesde(Instant enviosDesde) {
        this.enviosDesde = enviosDesde;
    }

    public void setUltimoEnvioEm(Instant ultimoEnvioEm) {
        this.ultimoEnvioEm = ultimoEnvioEm;
    }

    public void setConcluidoEm(Instant concluidoEm) {
        this.concluidoEm = concluidoEm;
    }

    public boolean podeEnviarCodigo(
            Instant agora,
            Duration intervaloMinimo,
            Duration janelaEnvios,
            int maxEnvios
    ) {
        if (ultimoEnvioEm != null
                && agora.isBefore(ultimoEnvioEm.plus(intervaloMinimo))) {
            return false;
        }

        boolean janelaExpirada = enviosDesde == null
                || !agora.isBefore(enviosDesde.plus(janelaEnvios));
        return janelaExpirada || enviosCodigo < maxEnvios;
    }

    public void registrarEnvioCodigo(
            Instant agora,
            Duration janelaEnvios
    ) {
        if (enviosDesde == null
                || !agora.isBefore(enviosDesde.plus(janelaEnvios))) {
            enviosDesde = agora;
            enviosCodigo = 0;
        }
        enviosCodigo++;
        ultimoEnvioEm = agora;
    }

    public boolean prepararTentativa(
            Instant agora,
            Duration janelaTentativas,
            int maxTentativas
    ) {
        if (tentativasDesde == null
                || !agora.isBefore(tentativasDesde.plus(janelaTentativas))) {
            tentativasDesde = agora;
            tentativas = 0;
        }
        return tentativas < maxTentativas;
    }

    public void registrarFalhaVerificacao() {
        tentativas++;
    }

    public void concluir(Instant instante) {
        concluidoEm = instante;
        codigoHash = null;
        senhaHash = null;
    }
}