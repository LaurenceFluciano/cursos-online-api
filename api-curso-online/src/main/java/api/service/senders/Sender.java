package api.service.senders;

public interface Sender {

    void send(String destinatario, String assunto, String mensagem);

}