package api.service.acesso;

import api.service.RegraDeNegocioException;

public class VerificacaoOperacaoInvalidaException
        extends RegraDeNegocioException {

    public VerificacaoOperacaoInvalidaException() {
        super("Solicitação ou código inválido.");
    }
}
