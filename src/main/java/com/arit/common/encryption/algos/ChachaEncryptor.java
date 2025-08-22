package com.arit.common.encryption.algos;

import com.arit.common.encryption.types.CustomEncryptionException;
import com.arit.common.encryption.types.IEncryptor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.modes.ChaCha20Poly1305;
import org.bouncycastle.crypto.params.AEADParameters;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.encoders.Hex;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.Function;

public class ChachaEncryptor extends AbstractEncryptor implements IEncryptor {
    private static final Logger LOGGER = LogManager.getLogger(ChachaEncryptor.class);
    private static final int KEY_LENGTH = 32;
    private static final int NONCE_LENGTH = 12;
    private static final int MAC_LENGTH = 128;
    private static final int ITERATIONS = 10000;
    private final byte[] aadBytes;
    private final byte[] keyBytes;

    public ChachaEncryptor(int minorVersion, String key, String salt) {
        super(key, salt);
        aadBytes = ChachaEncryptor.class.getSimpleName().getBytes(StandardCharsets.UTF_8);
        keyBytes = getSecretBytes();
    }

    @Override
    protected int getIterations() {
        return ITERATIONS;
    }

    @Override
    protected int getKeyLength() {
        return KEY_LENGTH;
    }

    @Override
    protected SecretKey getSecretKey() {
        return super.getSecretKey();
    }

    private AEADParameters createAEADParameters(byte[] key, byte[] nonce, byte[] aad) {
        LOGGER.debug("IV Bytes = {}", Hex.toHexString(key));
        return new AEADParameters(new KeyParameter(key), MAC_LENGTH, nonce, aad);
    }

    @Override
    protected String doEncrypt(String plainText, Function<String, String> handleSpecialChars) {
        LOGGER.debug("Getting encrypted");

        if (plainText == null || plainText.trim().isEmpty()) {
            LOGGER.error("parameters can't be null or blank or spaces");
            return null;
        }
        try {
            byte[] plainTextBytes = plainText.getBytes();
            IvParameterSpec iv = this.getIv(NONCE_LENGTH);
            byte[] ivBytes = iv.getIV();
            ChaCha20Poly1305 cipher = new ChaCha20Poly1305();
            AEADParameters parameters = createAEADParameters(keyBytes, ivBytes, aadBytes);
            cipher.init(true, parameters);

            byte[] ciphertext = new byte[cipher.getOutputSize(plainTextBytes.length)];
            int len = cipher.processBytes(plainTextBytes, 0, plainTextBytes.length, ciphertext, 0);
            cipher.doFinal(ciphertext, len);

            return padCipherWithIVOrNonce(handleSpecialChars, ivBytes, ciphertext);
        } catch (InvalidCipherTextException e) {
            throw new CustomEncryptionException("Error in Chacha encryption", e);
        }
    }

    @Override
    protected String doDecrypt(String encryptedText, Function<String, String> handleSpecialChars) {
        if (encryptedText == null || encryptedText.trim().isEmpty()) {
            LOGGER.error("parameters can't be null or blank or spaces");
            return null;
        }
        try {
            byte[] encryptedData = Base64.getDecoder().decode(handleSpecialChars.apply(encryptedText));
            if (encryptedData.length < NONCE_LENGTH) {
                // Handle the case where the encrypted data is too short
                // This could be an error condition, so you might want to log a message or throw
                // an exception
                return null;
            }
            byte[] ivBytes = new byte[NONCE_LENGTH];
            byte[] cipherText = new byte[encryptedData.length - NONCE_LENGTH];
            System.arraycopy(encryptedData, 0, ivBytes, 0, ivBytes.length);
            System.arraycopy(encryptedData, NONCE_LENGTH, cipherText, 0, cipherText.length);
            ChaCha20Poly1305 cipher = new ChaCha20Poly1305();
            AEADParameters parameters = createAEADParameters(keyBytes, ivBytes, aadBytes);
            cipher.init(false, parameters);

            byte[] plaintext = new byte[cipher.getOutputSize(cipherText.length)];
            int len = cipher.processBytes(cipherText, 0, cipherText.length, plaintext, 0);
            cipher.doFinal(plaintext, len);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new CustomEncryptionException("Error in Chacha encryption", e);
        }
    }
}
