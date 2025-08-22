package com.arit.common.encryption;

import com.arit.common.encryption.types.IEncryptor;
import org.junit.Assert;
import org.junit.Test;

import java.security.SecureRandom;
import java.util.Base64;

public class ChaChaEncryptTest {

    @Test
    public void testEncrypt() {
        byte[] key = new byte[32]; // 256-bit key
        byte[] nonce = new byte[12]; // 96-bit nonce
        String plaintext = "Hello, World!";
        byte[] aad = "Additional Data".getBytes();

        try {
            SecureRandom random = new SecureRandom();
            random.nextBytes(key);
            random.nextBytes(nonce);
            IEncryptor encryptor = EncryptorFactory.getEncryptor("2.0", Base64.getEncoder().encodeToString(key), Base64.getEncoder().encodeToString(nonce));
            String encrypted = encryptor.encrypt(plaintext);
            String decrypted = encryptor.decrypt(encrypted);
            Assert.assertEquals(plaintext, decrypted);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testEncryptUrlSafe() {
        String plainText = "Hello, World! This is Encryt.+/=";
        byte[] key = new byte[32]; // 256-bit key
        byte[] nonce = new byte[12];
        try {
            SecureRandom random = new SecureRandom();
            random.nextBytes(key);
            random.nextBytes(nonce);
            IEncryptor encryptor = EncryptorFactory.getEncryptor("2.0", Base64.getEncoder().encodeToString(key), Base64.getEncoder().encodeToString(nonce));
            String encrypted = encryptor.encryptUrlSafe(plainText);
            String decrypted = encryptor.decryptUrlSafe(encrypted);
            Assert.assertEquals(plainText, decrypted);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}

