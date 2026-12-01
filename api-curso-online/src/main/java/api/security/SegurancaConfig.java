package api.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.attribute.PosixFilePermissions;
import java.security.SecureRandom;
import java.time.Clock;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.server.resource.authentication.DelegatingJwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import org.springframework.security.web.SecurityFilterChain;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

import api.repository.acesso.UsuarioCredencialRepository;

import java.nio.file.Path;

@Configuration
@EnableMethodSecurity
public class SegurancaConfig {

        private static final Logger log =
                LoggerFactory.getLogger(SegurancaConfig.class);

        @Bean
        public SecurityFilterChain filtros(
                HttpSecurity http,
                RespostasDeSeguranca respostas,
                JwtAuthenticationConverter converter
        ) throws Exception {

                http
                        .csrf(csrf -> csrf.disable())

                        .sessionManagement(s -> s
                                .sessionCreationPolicy(
                                        SessionCreationPolicy.STATELESS
                                )
                        )

                        .authorizeHttpRequests(rotas -> rotas

                        .requestMatchers(
                                HttpMethod.POST,
                                "/auth/register",
                                "/auth/login",
                                "/auth/verify-email",
                                "/auth/resend-verification",
                                "/auth/forgot-password",
                                "/auth/change-password"
                        ).permitAll()
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/auth/register",
                                        "/auth/login",
                                        "/auth/verify-email",
                                        "/auth/resend-verification"
                                ).permitAll()

                                .requestMatchers(
                                        "/swagger-ui.html",
                                        "/swagger-ui/**",
                                        "/v3/api-docs/**",
                                        "/error"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/auth/login/2fa"
                                ).permitAll()

                                .anyRequest().hasAuthority("SCOPE_acesso")


                        )

                        .oauth2ResourceServer(rs -> rs
                                .jwt(jwt -> jwt
                                        .jwtAuthenticationConverter(converter)
                                )
                                .authenticationEntryPoint(respostas)
                                .accessDeniedHandler(respostas)
                        )

                        

                        .exceptionHandling(e -> e
                                .authenticationEntryPoint(respostas)
                                .accessDeniedHandler(respostas)
                        );

                return http.build();
        }

        @Bean
        public PasswordEncoder codificadorDeSenha(
                @Value("${seguranca.bcrypt.custo:12}") int custo
        ) {
                return new BCryptPasswordEncoder(custo);
        }

        @Bean
        public SecretKey chaveDosTokens(
                @Value("${seguranca.jwt.segredo:}") String segredo,
                @Value("${seguranca.jwt.arquivo}") String arquivo
        ) throws IOException {

        if (segredo != null && !segredo.isBlank()) {

                byte[] bytes = segredo.getBytes(StandardCharsets.UTF_8);

                if (bytes.length < 32) {
                throw new IllegalStateException(
                        "JWT_SEGREDO precisa ter pelo menos 32 bytes."
                );
                }

                log.info("Utilizando chave JWT configurada externamente.");

                return new SecretKeySpec(bytes, "HmacSHA256");
        }

        Path caminho = Path.of(arquivo).toAbsolutePath();

        Files.createDirectories(caminho.getParent());

        if (!Files.exists(caminho)) {

                byte[] bytes = new byte[32];

                new SecureRandom().nextBytes(bytes);

                try {

                Files.createFile(
                        caminho,
                        PosixFilePermissions.asFileAttribute(
                                PosixFilePermissions.fromString("rw-------")
                        )
                );

                Files.write(caminho, bytes);

                log.info("Nova chave JWT gerada e armazenada.");

                } catch (FileAlreadyExistsException e) {

                log.info("Arquivo de chave JWT já existente.");
                }
        }

        byte[] bytes = Files.readAllBytes(caminho);

        if (bytes.length != 32) {
                throw new IllegalStateException(
                        "Arquivo de chave JWT inválido."
                );
        }

        log.info("Chave JWT persistente carregada.");

        return new SecretKeySpec(bytes, "HmacSHA256");
        }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey chave) {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(chave)
        );
    }

    @Bean
    public JwtDecoder jwtDecoder(
        SecretKey chave,
        UsuarioCredencialRepository credencialRepository
    ) {

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(chave)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        OAuth2TokenValidator<Jwt> validacaoPadrao =
                JwtValidators.createDefaultWithIssuer(
                        TokenService.EMISSOR
                );

        decoder.setJwtValidator(jwt -> {

                OAuth2TokenValidatorResult resultadoPadrao =
                        validacaoPadrao.validate(jwt);

                if (resultadoPadrao.hasErrors()) {
                return resultadoPadrao;
                }

                try {

                long usuarioId = Long.parseLong(jwt.getSubject());

                Object claimVersao =
                        jwt.getClaims().get("versao_token");

                if (!(claimVersao instanceof Number numero)) {
                        return OAuth2TokenValidatorResult.failure(
                                new OAuth2Error(
                                        "invalid_token",
                                        "Token sem versão de credencial válida.",
                                        null
                                )
                        );
                }

                int versaoNoToken = numero.intValue();

                boolean valido = credencialRepository
                        .findById(usuarioId)
                        .map(credencial ->
                                credencial.getVersaoToken() == versaoNoToken
                        )
                        .orElse(false);

                return valido
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                                new OAuth2Error(
                                        "invalid_token",
                                        "Token revogado.",
                                        null
                                )
                        );

                } catch (NumberFormatException erro) {

                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error(
                                "invalid_token",
                                "Token inválido.",
                                null
                        )
                );
                }
        });

        return decoder;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter papeis =
                new JwtGrantedAuthoritiesConverter();

        papeis.setAuthoritiesClaimName("papeis");
        papeis.setAuthorityPrefix("ROLE_");

        JwtGrantedAuthoritiesConverter escopos =
                new JwtGrantedAuthoritiesConverter();

        escopos.setAuthoritiesClaimName("scope");
        escopos.setAuthorityPrefix("SCOPE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                new DelegatingJwtGrantedAuthoritiesConverter(
                        papeis,
                        escopos
                )
        );

        return converter;
    }

    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }
}