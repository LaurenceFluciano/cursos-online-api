package api.dto.academico.enturmacao;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record IniciarEnturmacoesRequest(
        List<@NotNull @Positive Long> enturmacaoIds
) {}
