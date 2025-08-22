package com.arit.common.encryption.algos;

import com.arit.common.encryption.types.CustomEncryptionException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.Function;

public class AESCBCEncryptor extends AbstractEncryptor {
    private static final Logger LOGGER = LogManager.getLogger(AESCBCEncryptor.class);
    private static final int IV_LENGTH = 16;
    private final Integer ITERATIONS;
    private final Integer KEY_LENGTH;
    private final SecretKey secretKey;

    public AESCBCEncryptor(int minorVersion, String key, String salt) {
        super(key, salt);

        this.KEY_LENGTH = 256;
        switch (minorVersion) {
            case 1:
                this.ITERATIONS = 65535;
                break;
            case 3:
                this.ITERATIONS = 2000;
                break;
            default:
                this.ITERATIONS = 10000;
        }
        secretKey = getSecretKey();
    }

    @Override
    protected int getIterations() {
        return this.ITERATIONS;
    }

    @Override
    protected int getKeyLength() {
        return this.KEY_LENGTH;
    }

    protected String doEncrypt(String plainText, Function<String, String> handleSpecialChars) {
        LOGGER.debug("Getting encrypted");

        if (plainText == null || plainText.trim().isEmpty()) {
            LOGGER.error("parameters can't be null or blank or spaces");
            return null;
        }
        try {
            IvParameterSpec ivSpec = getIv(IV_LENGTH);
            byte[] iv = ivSpec.getIV();
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, this.secretKey, ivSpec);

            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return padCipherWithIVOrNonce(handleSpecialChars, iv, cipherText);
        } catch (Exception e) {
            throw new CustomEncryptionException("Error encrypting", e);
        }
    }
    
    protected String doDecrypt(String encryptedText, Function<String, String> handleSpecialChars) {
        if (encryptedText == null || encryptedText.trim().isEmpty()) {
            LOGGER.error("parameters can't be null or blank or spaces");
            return null;
        }
        try {
            byte[] encryptedData = Base64.getDecoder().decode(handleSpecialChars.apply(encryptedText));
            if (encryptedData.length < IV_LENGTH) {
                // Handle the case where the encrypted data is too short
                // This could be an error condition, so you might want to log a message or throw
                // an exception
                return null;
            }
            byte[] iv = new byte[IV_LENGTH];
            byte[] cipherText = new byte[encryptedData.length - IV_LENGTH];
            System.arraycopy(encryptedData, 0, iv, 0, iv.length);
            IvParameterSpec ivspec = new IvParameterSpec(iv);
            System.arraycopy(encryptedData, IV_LENGTH, cipherText, 0, cipherText.length);

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, this.secretKey, ivspec);
            byte[] decryptedText = cipher.doFinal(cipherText);
            return new String(decryptedText, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new CustomEncryptionException("Error decrypting", e);
        }
    }


}
