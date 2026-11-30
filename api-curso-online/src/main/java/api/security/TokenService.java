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

    private final JwtEncoder encoder;
    private final Clock relogio;
    private final Duration validadeAcesso;

    public TokenService(
            JwtEncoder encoder,
            Clock relogio,
            @Value("${seguranca.jwt.validade:30m}")
            Duration validadeAcesso
    ) {
        this.encoder = encoder;
        this.relogio = relogio;
        this.validadeAcesso = validadeAcesso;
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
}