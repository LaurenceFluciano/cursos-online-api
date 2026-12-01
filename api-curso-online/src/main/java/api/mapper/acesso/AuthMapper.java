package api.mapper.acesso;

import api.dto.acesso.LoginResponse;

public final class AuthMapper {

    private AuthMapper() { }

    public static LoginResponse toResponse(
            String accessToken,
            long expiresIn
    ) {

        return new LoginResponse(
                accessToken,
                "Bearer",
                expiresIn,
                false,
                null
        );
    }

    public static LoginResponse toResponsePendente(
            String desafio,
            long expiresIn
    ) {

        return new LoginResponse(
                null,
                null,
                expiresIn,
                true,
                desafio
        );
    }
}