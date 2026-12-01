package api.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class TotpCriptografia {

    private static final String ALGORITMO =
            "AES/GCM/NoPadding";

    private static final int TAMANHO_IV = 12;

    private static final int TAMANHO_TAG = 128;

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private final SecretKey chave;

    public TotpCriptografia(
            @Value("${seguranca.totp.chave:}") String segredo
    ) {

        if (segredo.isBlank()) {
            throw new IllegalStateException(
                    "TOTP_CHAVE não configurada."
            );
        }

        byte[] bytes = Base64.getDecoder().decode(segredo);

        if (bytes.length != 32) {
            throw new IllegalStateException(
                    "TOTP_CHAVE deve representar exatamente 32 bytes."
            );
        }

        this.chave = new SecretKeySpec(bytes, "AES");
    }

    public String criptografar(String segredo) {

        try {

            byte[] iv = new byte[TAMANHO_IV];

            RANDOM.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(ALGORITMO);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    chave,
                    new GCMParameterSpec(TAMANHO_TAG, iv)
            );

            byte[] criptografado = cipher.doFinal(
                    segredo.getBytes(StandardCharsets.UTF_8)
            );

            byte[] resultado = ByteBuffer
                    .allocate(iv.length + criptografado.length)
                    .put(iv)
                    .put(criptografado)
                    .array();

            return Base64.getEncoder()
                    .encodeToString(resultado);

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Não foi possível criptografar o segredo TOTP.",
                    e
            );
        }
    }

    public String descriptografar(String segredoCriptografado) {

        try {

            byte[] dados = Base64.getDecoder()
                    .decode(segredoCriptografado);

            if (dados.length < TAMANHO_IV + TAMANHO_TAG / 8) {
                throw new IllegalArgumentException(
                        "Segredo TOTP criptografado inválido."
                );
            }

            ByteBuffer buffer = ByteBuffer.wrap(dados);

            byte[] iv = new byte[TAMANHO_IV];

            buffer.get(iv);

            byte[] criptografado = new byte[buffer.remaining()];

            buffer.get(criptografado);

            Cipher cipher = Cipher.getInstance(ALGORITMO);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    chave,
                    new GCMParameterSpec(TAMANHO_TAG, iv)
            );

            return new String(
                    cipher.doFinal(criptografado),
                    StandardCharsets.UTF_8
            );

        } catch (GeneralSecurityException | IllegalArgumentException e) {

            throw new IllegalStateException(
                    "Não foi possível descriptografar o segredo TOTP.",
                    e
            );
        }
    }
}