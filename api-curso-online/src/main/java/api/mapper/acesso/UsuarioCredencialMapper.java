package api.mapper.acesso;

import api.model.acesso.UsuarioCredencial;
import api.model.acesso.OperacaoPendente;

public final class UsuarioCredencialMapper {

    private UsuarioCredencialMapper() { }


    public static UsuarioCredencial toEntity(OperacaoPendente operacao) {
        return new UsuarioCredencial(
                operacao.getUsuario(),
                operacao.getSenhaHash()
        );
    }
}
