package api.security;

import java.time.Instant;

public class ContaBloqueadaException extends RuntimeException {

    private final Instant ate;

    public ContaBloqueadaException(Instant ate) {
        super(
            "Muitas tentativas erradas. Conta bloqueada "
            + "temporariamente; tente de novo mais tarde."
        );

        this.ate = ate;
    }

    public Instant getAte() {
        return ate;
    }
}