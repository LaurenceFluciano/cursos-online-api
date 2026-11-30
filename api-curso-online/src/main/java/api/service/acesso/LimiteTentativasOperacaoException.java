package api.service.acesso;

import java.time.Instant;

public class LimiteTentativasOperacaoException extends RuntimeException {

    private final Instant tentarNovamenteEm;

    public LimiteTentativasOperacaoException(Instant tentarNovamenteEm) {
        super("Limite de tentativas excedido.");
        this.tentarNovamenteEm = tentarNovamenteEm;
    }

    public Instant getTentarNovamenteEm() {
        return tentarNovamenteEm;
    }
}
