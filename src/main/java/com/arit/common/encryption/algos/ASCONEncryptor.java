package com.arit.common.encryption.algos;

import com.arit.common.encryption.types.CustomEncryptionException;
import com.arit.common.encryption.types.IEncryptor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.engines.AsconEngine;
import org.bouncycastle.crypto.params.AEADParameters;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.encoders.Hex;

import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.function.Function;


public class ASCONEncryptor extends AbstractEncryptor implements IEncryptor {
    private static final Logger LOGGER = LogManager.getLogger(ASCONEncryptor.class);
    private static final byte KEY_LENGTH_BYTES = 16;
    private static final byte NONCE_LENGTH = 16;
    private static final int ITERATIONS = 10000;
    private static final int MAC_LENGTH = 128;
    private final byte[] keyBytes;

    public ASCONEncryptor(int minorVersion, String key, String salt) {
        super(key, salt);
        keyBytes = getSecretBytes();
    }

    @Override
    protected int getIterations() {
        return ITERATIONS;
    }

    @Override
    protected int getKeyLength() {
        return KEY_LENGTH_BYTES;
    }


    @Override
    protected byte[] getSecretBytes() {
        return this.toBase64WithPadding(this.getKey(), KEY_LENGTH_BYTES);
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
            byte[] nonce = iv.getIV();
            AsconEngine cipher = new AsconEngine(AsconEngine.AsconParameters.ascon128);
            System.out.printf("Nonce : %s\n", Hex.toHexString(nonce));
            AEADParameters parameters = new AEADParameters(new KeyParameter(keyBytes), MAC_LENGTH, nonce, this.getSalt().getBytes(StandardCharsets.UTF_8));
            cipher.init(true, parameters);

            byte[] ciphertext = new byte[cipher.getOutputSize(plainTextBytes.length)];
            int len = cipher.processBytes(plainTextBytes, 0, plainTextBytes.length, ciphertext, 0);
            cipher.doFinal(ciphertext, len);

            return padCipherWithIVOrNonce(handleSpecialChars, nonce, ciphertext);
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
                return null;
            }
            byte[] nonce = new byte[NONCE_LENGTH];
            byte[] cipherText = new byte[encryptedData.length - NONCE_LENGTH];
            System.arraycopy(encryptedData, 0, nonce, 0, nonce.length);
            System.arraycopy(encryptedData, NONCE_LENGTH, cipherText, 0, cipherText.length);
            AsconEngine cipher = new AsconEngine(AsconEngine.AsconParameters.ascon128);
            System.out.printf("Nonce : %s\n", Hex.toHexString(nonce));
            AEADParameters parameters = new AEADParameters(new KeyParameter(keyBytes), MAC_LENGTH, nonce, this.getSalt().getBytes(StandardCharsets.UTF_8));
            cipher.init(false, parameters);

            byte[] plaintext = new byte[cipher.getOutputSize(cipherText.length)];
            int len = cipher.processBytes(cipherText, 0, cipherText.length, plaintext, 0);
            cipher.doFinal(plaintext, len);
            return new String(plaintext, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new CustomEncryptionException("Error in Ascon encryption", e);
        }
    }
}