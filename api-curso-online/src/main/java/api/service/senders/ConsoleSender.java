package api.service.senders;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(
    prefix = "app.sender",
    name = "type",
    havingValue = "console"
)
public class ConsoleSender implements Sender {

    @Override
    public void send(
            String destinatario,
            String assunto,
            String mensagem
    ) {
        System.out.println("""

            ========== CONSOLE SENDER ==========
            Destinatário: %s
            Assunto: %s

            %s
            ====================================

            """.formatted(destinatario, assunto, mensagem));
    }
}