package api.dto.acesso;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TotpDesativarRequest(

        @NotBlank
        String senha,

        @NotBlank
        @Pattern(regexp = "[0-9]{6}")
        String codigo

) {}