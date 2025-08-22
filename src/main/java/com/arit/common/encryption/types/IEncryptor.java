package com.arit.common.encryption.types;

public interface IEncryptor {
    /**
     * This method encrypts the data using secretKey and salt and returns Base64 encoded string with UTF-8 charset.
     * <p>
     * This method should not be used for URL-Safe encryption where special characters (+, /, =)  must not be in the encrypted string.
     * For Url-safe encryption , use another method encryptUrlSafe(...)  available in this class.
     * However for all other kinds of data encryption, use this method as it will perform Faster than encryptUrlSafe method.
     * <p>
     * Note: parameters can't be null or blank or spaces
     *
     * @param strToEncrypt text to be encrypted
     * @return Encrypted String
     * It returns null if there occurs any error.
     * You can check actual errors in logs.
     */

    String encrypt(String strToEncrypt);

    String decrypt(String strToDecrypt);

    String encryptUrlSafe(String strToEncrypt);

    String decryptUrlSafe(String strToDecrypt);
}
