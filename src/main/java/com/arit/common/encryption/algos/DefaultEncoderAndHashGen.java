package com.arit.common.encryption.algos;

import com.arit.common.encryption.types.IEncoder;

import java.util.function.Function;

public class DefaultEncoderAndHashGen extends AbstractEncryptor implements IEncoder {

    @Override
    protected int getIterations() {
        throw new UnsupportedOperationException();
    }

    @Override
    protected int getKeyLength() {
        throw new UnsupportedOperationException();
    }

    @Override
    protected String doEncrypt(String plainText, Function<String, String> handleSpecialChars) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected String doDecrypt(String cipherText, Function<String, String> handleSpecialChars) {
        throw new UnsupportedOperationException();
    }
}
