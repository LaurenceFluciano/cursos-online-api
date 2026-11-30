package api.mapper.acesso;

import api.model.acesso.RegistroPendente;
import api.model.identidade.Usuario;

import java.time.Instant;

public final class RegistroPendenteMapper {

    private RegistroPendenteMapper() { }

    public static RegistroPendente toEntity(
            Usuario usuario,
            String senhaHash,
            String codigoHash,
            Instant expiraEm
    ) {
        return new RegistroPendente(
                usuario,
                senhaHash,
                codigoHash,
                expiraEm
        );
    }

    public static RegistroPendente toUpdate(
            RegistroPendente registro,
            String codigoHash,
            Instant expiraEm,
            Integer tentativas
    ) {
        registro.setCodigoHash(codigoHash);
        registro.setExpiraEm(expiraEm);
        registro.setTentativas(tentativas);

        return registro;
    }
}