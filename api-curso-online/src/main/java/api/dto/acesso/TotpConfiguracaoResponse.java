package api.dto.acesso;

public record TotpConfiguracaoResponse(

        String segredo,

        String uri,

        String qrCodeSvg

) {}