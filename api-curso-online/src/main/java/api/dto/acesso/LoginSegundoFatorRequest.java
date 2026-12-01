package api.dto.acesso;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginSegundoFatorRequest(

        @NotBlank
        String desafio,

        @NotBlank
        @Pattern(regexp = "[0-9]{6}")
        String codigo

) {}