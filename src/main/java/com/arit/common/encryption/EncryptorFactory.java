package com.arit.common.encryption;

import com.arit.common.encryption.algos.AESCBCEncryptor;
import com.arit.common.encryption.algos.ASCONEncryptor;
import com.arit.common.encryption.algos.ChachaEncryptor;
import com.arit.common.encryption.algos.DefaultEncoderAndHashGen;
import com.arit.common.encryption.types.IEncoder;
import com.arit.common.encryption.types.IEncryptor;
import com.arit.common.encryption.types.IHashGenerator;

import java.math.BigDecimal;
import java.math.BigInteger;

public class EncryptorFactory {
	private static final DefaultEncoderAndHashGen defaultEncoder = new DefaultEncoderAndHashGen();

	public static IEncryptor getEncryptor(String version, String key, String salt) {
		BigDecimal bigDecimal = new BigDecimal(version);
		BigInteger versionNo = bigDecimal.multiply(new BigDecimal("10")).toBigInteger();
		int majorVersion = versionNo.intValue() / 10;
		int minorVersion = versionNo.intValue() % 10;
		switch (majorVersion) {
		case 2:
			return new ChachaEncryptor(minorVersion, key, salt);
		case 3:
			return new ASCONEncryptor(minorVersion, key, salt);
		case 1:
		default:
			if (minorVersion < 1 || minorVersion > 3) {
				minorVersion = 2;
			}
			return new AESCBCEncryptor(minorVersion, key, salt);
		}
	}

	public static IEncoder getEncoder() {
		return defaultEncoder;
	}

	public static IHashGenerator getHashGenerator() {
		return defaultEncoder;
	}
}
