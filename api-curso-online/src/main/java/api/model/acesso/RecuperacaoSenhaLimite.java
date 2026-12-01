package api.model.acesso;

import java.time.Duration;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "recuperacao_senha_limite")
public class RecuperacaoSenhaLimite {

    private static final Duration[] INTERVALOS = {
        Duration.ofSeconds(15),
        Duration.ofSeconds(60),
        Duration.ofHours(1),
        Duration.ofHours(24)
    };

    @Id
    @Column(name = "email_normalizado", length = 255)
    private String emailNormalizado;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "envios", nullable = false)
    private Integer envios = 0;

    @Column(name = "ultimo_envio_em")
    private Instant ultimoEnvioEm;

    protected RecuperacaoSenhaLimite() {}

    public RecuperacaoSenhaLimite(String emailNormalizado, Long usuarioId) {
        this.emailNormalizado = emailNormalizado;
        this.usuarioId = usuarioId;
    }

    public boolean registrarEnvioSePermitido(Instant agora) {
        if (ultimoEnvioEm != null) {
            if (envios == null || envios < 1 || envios > INTERVALOS.length) {
                throw new IllegalStateException("Contador de envios inválido.");
            }
            Duration intervalo = INTERVALOS[envios - 1];
            if (agora.isBefore(ultimoEnvioEm.plus(intervalo))) {
                return false;
            }
            if (envios == INTERVALOS.length) {
                envios = 0;
            }
        }

        envios++;
        ultimoEnvioEm = agora;
        return true;
    }
}
