package api.service.senders;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(
    prefix = "app.sender",
    name = "type",
    havingValue = "email"
)
public class EmailSender implements Sender {

    @Override
    public void send(
            String destinatario,
            String assunto,
            String mensagem
    ) {
        throw new UnsupportedOperationException("Not implemented");
    }
}