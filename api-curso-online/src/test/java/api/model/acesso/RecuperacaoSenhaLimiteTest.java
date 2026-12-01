package api.model.acesso;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class RecuperacaoSenhaLimiteTest {

    private final Instant inicio = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void aplicaIntervalosProgressivosEReiniciaAposQuartaEspera() {
        RecuperacaoSenhaLimite limite = new RecuperacaoSenhaLimite("user@example.com", 7L);

        assertTrue(limite.registrarEnvioSePermitido(inicio));
        assertFalse(limite.registrarEnvioSePermitido(inicio.plusSeconds(14)));
        assertTrue(limite.registrarEnvioSePermitido(inicio.plusSeconds(15)));
        assertFalse(limite.registrarEnvioSePermitido(inicio.plusSeconds(74)));
        assertTrue(limite.registrarEnvioSePermitido(inicio.plusSeconds(75)));
        assertFalse(limite.registrarEnvioSePermitido(inicio.plusSeconds(3_674)));
        assertTrue(limite.registrarEnvioSePermitido(inicio.plusSeconds(3_675)));
        assertFalse(limite.registrarEnvioSePermitido(inicio.plusSeconds(90_074)));
        assertTrue(limite.registrarEnvioSePermitido(inicio.plusSeconds(90_075)));
        assertFalse(limite.registrarEnvioSePermitido(inicio.plusSeconds(90_089)));
        assertTrue(limite.registrarEnvioSePermitido(inicio.plusSeconds(90_090)));
    }

    @Test
    void solicitacaoRecusadaNaoProlongaEspera() {
        RecuperacaoSenhaLimite limite = new RecuperacaoSenhaLimite("user@example.com", 7L);

        assertTrue(limite.registrarEnvioSePermitido(inicio));
        assertFalse(limite.registrarEnvioSePermitido(inicio.plusSeconds(10)));
        assertTrue(limite.registrarEnvioSePermitido(inicio.plusSeconds(15)));
    }
}
