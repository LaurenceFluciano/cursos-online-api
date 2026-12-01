package api.dto.acesso;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados necessários para configurar o autenticador TOTP")
public record TotpConfiguracaoResponse(

        @Schema(
                description = "Segredo TOTP codificado em Base32. Informação sensível.",
                example = "SEGREDO_BASE32"
        )
        String segredo,

        @Schema(
                description = "URI de configuração do aplicativo autenticador no formato otpauth",
                example = "otpauth://totp/EduBeans:usuario@example.com?secret=SEGREDO_BASE32&issuer=EduBeans"
        )
        String uri,

        @Schema(
                description = "QR Code em formato SVG contendo os dados de configuração do autenticador",
                example = "<svg xmlns=\"http://www.w3.org/2000/svg\">...</svg>"
        )
        String qrCodeSvg

) {}