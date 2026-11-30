package api.mapper.acesso;

import api.model.acesso.OperacaoPendente;
import api.model.acesso.TipoOperacao;
import api.model.identidade.Usuario;

import java.time.Instant;

public final class OperacaoPendenteMapper {

    private OperacaoPendenteMapper() { }

    public static OperacaoPendente toEntity(
            Usuario usuario,
            TipoOperacao tipoOperacao,
            String senhaHash,
            String codigoHash,
            Instant expiraEm
    ) {
        return new OperacaoPendente(
                usuario,
                tipoOperacao,
                senhaHash,
                codigoHash,
                expiraEm
        );
    }

}