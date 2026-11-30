package api.service.acesso;

import api.service.senders.Sender;
import org.springframework.stereotype.Service;

@Service
class EnviarCodigoAcessoService {

    private final Sender sender;

    EnviarCodigoAcessoService(Sender sender) {
        this.sender = sender;
    }

    void enviar(String email, String codigo) {
        sender.send(
                email,
                "EduBeans - Código de verificação",
                """
                Olá!

                Seu código de verificação é:

                %s

                Caso não tenha solicitado acesso à plataforma,
                ignore esta mensagem.

                Equipe EduBeans.
                """.formatted(codigo)
        );
    }
}