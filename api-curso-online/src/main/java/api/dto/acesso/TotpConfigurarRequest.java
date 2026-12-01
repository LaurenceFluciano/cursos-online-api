package api.dto.acesso;

import jakarta.validation.constraints.NotBlank;

public record TotpConfigurarRequest(

        @NotBlank
        String senha

) {}