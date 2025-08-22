package com.arit.common.encryption.types;

public interface IEncoder {
    String encode(String text);

    String decode(String text);
}
