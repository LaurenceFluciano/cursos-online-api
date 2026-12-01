package api.security;

import api.model.identidade.Usuario;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class TokenService {

    public static final String EMISSOR = "edubeans";

    public static final String ESCOPO_ACESSO = "acesso";

    public static final String ESCOPO_DESAFIO = "segundo-fator";

    private static final Duration VALIDADE_DESAFIO =
        Duration.ofMinutes(5);

    private final JwtEncoder encoder;
    private final Clock relogio;
    private final Duration validadeAcesso;
    private final JwtDecoder decoder;

    public TokenService(
            JwtEncoder encoder,
            Clock relogio,
            @Value("${seguranca.jwt.validade:30m}")
            Duration validadeAcesso,
            JwtDecoder decoder
    ) {
        this.encoder = encoder;
        this.relogio = relogio;
        this.validadeAcesso = validadeAcesso;
        this.decoder = decoder;
    }

    public Jwt gerarAcesso(Usuario usuario, int versaoToken) {

        Instant agora = relogio.instant();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .subject(usuario.getId().toString())
                .issuedAt(agora)
                .expiresAt(agora.plus(validadeAcesso))
                .id(UUID.randomUUID().toString())
                .claim("versao_token", versaoToken)

                .claim("nome", usuario.getNome())

                .claim(
                        "papeis",
                        usuario.getPapeis()
                                .stream()
                                .map(Enum::name)
                                .toList()
                )

                .claim("scope", ESCOPO_ACESSO)

                .build();

        JwsHeader cabecalho = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(
                        cabecalho,
                        claims
                )
        );
    }


    public Jwt gerarDesafio(Usuario usuario, int versaoToken) {

        Instant agora = relogio.instant();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .subject(usuario.getId().toString())
                .issuedAt(agora)
                .expiresAt(agora.plus(VALIDADE_DESAFIO))
                .id(UUID.randomUUID().toString())

                .claim("versao_token", versaoToken)

                .claim("scope", ESCOPO_DESAFIO)
                .build();

        JwsHeader cabecalho = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(
                        cabecalho,
                        claims
                )
        );
   }




    public Long lerDesafio(String desafio) {

        try {

                Jwt jwt = decoder.decode(desafio);

                if (!ESCOPO_DESAFIO.equals(
                        jwt.getClaimAsString("scope")
                )) {
                throw new CredenciaisInvalidasException(
                        "Desafio de autenticação inválido."
                );
                }

                if (jwt.getExpiresAt() == null
                        || !relogio.instant().isBefore(
                                jwt.getExpiresAt()
                        )) {

                throw new CredenciaisInvalidasException(
                        "Desafio de autenticação expirado."
                );
                }

                return Long.parseLong(jwt.getSubject());

        } catch (JwtException | IllegalArgumentException e) {

                throw new CredenciaisInvalidasException(
                        "Desafio inválido ou expirado. "
                        + "Realize o login novamente."
                );
        }
    }
}