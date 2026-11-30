package api.mapper.acesso;

import api.dto.acesso.LoginResponse;
import api.dto.acesso.MensagemResponse;

public final class AuthMapper {

    private AuthMapper() { }

    public static LoginResponse toResponse(String accessToken, Long expiresIn) {
        return new LoginResponse(accessToken, "Bearer", expiresIn);
    }

    public static MensagemResponse toResponse(String mensagem) {
        return new MensagemResponse(mensagem);
    }
}
