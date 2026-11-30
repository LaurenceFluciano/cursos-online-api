package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Mensagem retornada pela API")
public record MensagemResponse(

    @Schema(
        description = "Mensagem referente à operação realizada",
        example = "Solicitação recebida com sucesso."
    )
    String mensagem

) {}