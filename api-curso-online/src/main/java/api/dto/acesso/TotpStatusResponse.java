package api.dto.acesso;

import java.time.Instant;

public record TotpStatusResponse(

        boolean ativo,

        Instant ativadoEm

) {}