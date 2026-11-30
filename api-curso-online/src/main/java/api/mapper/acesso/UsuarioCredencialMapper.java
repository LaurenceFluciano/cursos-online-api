package api.mapper.acesso;

import api.model.acesso.UsuarioCredencial;
import api.model.acesso.RegistroPendente;

public final class UsuarioCredencialMapper {

    private UsuarioCredencialMapper() { }


    public static UsuarioCredencial toEntity(RegistroPendente registro) {
        return new UsuarioCredencial(registro.getUsuario(), registro.getSenhaHash());
    }
}
