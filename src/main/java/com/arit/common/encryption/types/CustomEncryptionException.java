package com.arit.common.encryption.types;

/**
 * For throwing any custom exception for Encryption utilities
 *
 * @author sanjayshankar
 */
public class CustomEncryptionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CustomEncryptionException(String errorMessage) {
        super(errorMessage);
    }

    public CustomEncryptionException(String errorMessage, Throwable e) {
        super(errorMessage, e);
    }

}
