package com.arit.common.encryption;

import com.arit.common.encryption.types.CustomEncryptionException;
import com.arit.common.encryption.types.IEncryptor;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class AES256EncryptTest {

    @Test
    public void testEncode() {
        String input = "Hello, World!";
        String expectedEncoded = "SGVsbG8sIFdvcmxkIQ=="; 
        assertEquals(expectedEncoded, EncryptorFactory.getEncoder().encode(input));
    }

    @Test
    public void testDecode() {
        String input = "SGVsbG8sIFdvcmxkIQ=="; 
        String expectedDecoded = "Hello, World!";
        assertEquals(expectedDecoded, EncryptorFactory.getEncoder().decode(input));
    }

    @Test
    public void testEncrypt() {
        String input = "Hello, World! This is Encryt";
        String secretKey = "MySecretKey";
        String salt = "MySalt";
        String encrypted = EncryptorFactory.getEncryptor("1.2", secretKey, salt).encrypt(input);
        // You may need to update this with the actual expected value after encryption
        assertNotNull(encrypted);
        System.out.println(encrypted);
    }


    @Test
    public void testMinorVersion4() {
        String input = "Hello, World! This is Encryt";
        String secretKey = "MySecretKey";
        String salt = "MySalt";
        IEncryptor encryptor = EncryptorFactory.getEncryptor("1.4", secretKey, salt);
        String encrypted = encryptor.encrypt(input);
        assertNotNull(encrypted);
        String decrypted = encryptor.decrypt(encrypted);
        assertEquals(input, decrypted);
    }


    @Test
    public void testEncrypt256() {
        String input = "Hello, World! This is Encryt";
        String secretKey = "MySecretKey";
        String salt = "MySalt";
        IEncryptor encryptor = EncryptorFactory.getEncryptor("1.1", secretKey, salt);
        String encrypted = encryptor.encrypt(input);
        assertNotNull(encrypted);
        String decrypted = encryptor.decrypt(encrypted);
        assertEquals(input, decrypted);
    }


    @Test
    public void testDecrypt() {
        String expectedDecrypted = "Hello, World! This is Encryt";  // This should be the expected decrypted value
        String encryptedValue = "RY3zre3Ko7cAGW0ml4eTfNoCX3q/xMC/UIsTWY7uaCaAwVsbu1L2R7wOFfzua0lO"; // Replace with the actual encrypted value obtained from testEncrypt()
        String secretKey = "MySecretKey";
        String salt = "MySalt";
        String decrypted = EncryptorFactory.getEncryptor("1.2", secretKey, salt).decrypt(encryptedValue);
        assertEquals(expectedDecrypted, decrypted);
    }

    @Test
    public void testEncryptUrlSafe() {
        String input = "Hello, World! This is Encryt.+/=";
        String secretKey = "MySecretKey";
        String salt = "MySalt";
        String encrypted = EncryptorFactory.getEncryptor("1.2", secretKey, salt).encryptUrlSafe(input);
        assertNotNull(encrypted);
    }

    @Test
    public void testDecryptUrlSafe() {
        String secretKey = "MySecretKey";
        String salt = "MySalt";
        String expectedDecrypted = "Hello, World! This is Encryt.+/=";
        IEncryptor encryptor = EncryptorFactory.getEncryptor("1.2", secretKey, salt);
        String encrypted = encryptor.encryptUrlSafe(expectedDecrypted);
        String decrypted = encryptor.decryptUrlSafe(encrypted);
        assertEquals(expectedDecrypted, decrypted);
    }

    @Test
    public void testGenerateHash() {
        String text = "sanjay shankar";
        //hashed text:715ba92edddbeb27de203175b5330ec729b938a21f0d6b0f6612a599602b47a0

        String hashedData = null;
        try {
            hashedData = EncryptorFactory.getHashGenerator().generateHash(text);
        } catch (CustomEncryptionException e) {
            System.err.println("exception during running test case -testGenerateHash ");
        }
        assertNotNull(hashedData);
    }
}

