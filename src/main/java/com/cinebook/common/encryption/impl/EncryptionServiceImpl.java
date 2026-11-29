
package com.cinebook.common.encryption.impl;

import com.cinebook.common.encryption.EncryptionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

@Service
public class EncryptionServiceImpl implements EncryptionService {

    private static final String AES_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private static final byte[] FIXED_IV = new byte[] {
            0x00, 0x01, 0x02, 0x03,
            0x04, 0x05, 0x06, 0x07,
            0x08, 0x09, 0x0A, 0x0B,
            0x0C, 0x0D, 0x0E, 0x0F
    };

    private static final int HMAC_LENGTH = 32;

    private final SecretKeySpec aesKey;
    private final SecretKeySpec hmacKey;

    public EncryptionServiceImpl(
            @Value("${app.encryption.secret}") String aesSecret,
            @Value("${app.encryption.hmac-secret}") String hmacSecret
    ) {
        byte[] aesKeyBytes = Base64.getDecoder().decode(aesSecret);
        byte[] hmacKeyBytes = Base64.getDecoder().decode(hmacSecret);

        if (aesKeyBytes.length != 32 || hmacKeyBytes.length != 32) {
            throw new IllegalArgumentException(
                    "AES and HMAC keys must each be exactly 32 bytes"
            );
        }

        this.aesKey = new SecretKeySpec(aesKeyBytes, "AES");
        this.hmacKey = new SecretKeySpec(hmacKeyBytes, HMAC_ALGORITHM);
    }

    @Override
    public String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return plainText;
        }

        try {
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);

            cipher.init(
                    Cipher.ENCRYPT_MODE,
                    aesKey,
                    new IvParameterSpec(FIXED_IV)
            );

            byte[] ciphertext = cipher.doFinal(
                    plainText.getBytes(StandardCharsets.UTF_8)
            );

            // Payload = IV + ciphertext.
            byte[] payload = new byte[FIXED_IV.length + ciphertext.length];

            System.arraycopy(FIXED_IV, 0, payload, 0, FIXED_IV.length);
            System.arraycopy(
                    ciphertext, 0,
                    payload, FIXED_IV.length,
                    ciphertext.length
            );

            // Authenticate IV + ciphertext.
            byte[] hmac = generateHmac(payload);

            byte[] finalData =
                    new byte[payload.length + hmac.length];

            System.arraycopy(payload, 0, finalData, 0, payload.length);
            System.arraycopy(
                    hmac, 0,
                    finalData, payload.length,
                    hmac.length
            );

            return "v3:" + Base64.getEncoder().encodeToString(finalData);

        } catch (Exception exception) {
            throw new IllegalStateException("Encryption failed", exception);
        }
    }

    @Override
    public String decrypt(String encryptedText) {
        if (encryptedText == null || encryptedText.isEmpty()) {
            return encryptedText;
        }

        try {
            if (!encryptedText.startsWith("v3:")) {
                throw new IllegalArgumentException(
                        "Unsupported encrypted data version"
                );
            }

            byte[] finalData = Base64.getDecoder()
                    .decode(encryptedText.substring(3));

            if (finalData.length < 64
                    || (finalData.length - 48) % 16 != 0) {
                throw new IllegalArgumentException("Invalid encrypted data");
            }

            int payloadLength = finalData.length - HMAC_LENGTH;

            byte[] payload =
                    Arrays.copyOfRange(finalData, 0, payloadLength);

            byte[] receivedHmac =
                    Arrays.copyOfRange(finalData, payloadLength, finalData.length);

            byte[] calculatedHmac = generateHmac(payload);

            if (!MessageDigest.isEqual(receivedHmac, calculatedHmac)) {
                throw new SecurityException(
                        "Encrypted data authentication failed"
                );
            }

            byte[] iv = Arrays.copyOfRange(payload, 0, 16);
            byte[] ciphertext = Arrays.copyOfRange(payload, 16, payload.length);

            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);

            cipher.init(
                    Cipher.DECRYPT_MODE,
                    aesKey,
                    new IvParameterSpec(iv)
            );

            byte[] plaintext = cipher.doFinal(ciphertext);

            return new String(plaintext, StandardCharsets.UTF_8);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Decryption failed. Data may be corrupted or keys may be incorrect.",
                    exception
            );
        }
    }

    private byte[] generateHmac(byte[] data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(hmacKey);
        return mac.doFinal(data);
    }
}
