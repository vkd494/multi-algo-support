package com.arit.common.encryption.algos;

import com.arit.common.encryption.types.CustomEncryptionException;
import com.arit.common.encryption.types.IEncoder;
import com.arit.common.encryption.types.IEncryptor;
import com.arit.common.encryption.types.IHashGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.function.Function;

public abstract class AbstractEncryptor implements IEncryptor, IEncoder, IHashGenerator {
	private static final Logger LOGGER = LogManager.getLogger(AbstractEncryptor.class);
	private final String key;
	private final String salt;
	protected SecureRandom secureRandom = new SecureRandom();

	public AbstractEncryptor() {
		this.key = "";
		this.salt = "";
	}

	public AbstractEncryptor(String key, String salt) {
		if (key == null || salt == null || key.isEmpty() || salt.isEmpty()) {
			throw new CustomEncryptionException("Key and salt are required");
		}
		this.key = key;
		this.salt = salt;
	}

	public String getKey() {
		return key;
	}

	public String getSalt() {
		return salt;
	}

	@Override
	public String encode(String text) {
		if (text == null || text.trim().isEmpty()) {
			LOGGER.error("parameter can't be null or blank or spaces");
			return null;
		}

		String encoded = "";
		encoded = new String(Base64.getEncoder().encode(text.getBytes()), StandardCharsets.UTF_8);

		return encoded;
	}

	protected byte[] getSecretBytes() {
		try {
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			PBEKeySpec spec = new PBEKeySpec(this.getKey().toCharArray(), this.getSalt().getBytes(), getIterations(),
					getKeyLength() * 8);
			return Arrays.copyOf(factory.generateSecret(spec).getEncoded(), getKeyLength());
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new CustomEncryptionException("Error creating secret key", e);
		}
	}

	protected SecretKey getSecretKey() {
		try {
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			KeySpec spec = new PBEKeySpec(this.getKey().toCharArray(), this.getSalt().getBytes(), getIterations(),
					getKeyLength());
			SecretKey tmp = factory.generateSecret(spec);
			return new SecretKeySpec(tmp.getEncoded(), "AES");
		} catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
			throw new CustomEncryptionException("Error creating secret key", e);
		}
	}

	protected String padCipherWithIVOrNonce(Function<String, String> handleSpecialChars, byte[] ivOrNonce,
			byte[] cipherText) {
		byte[] encryptedData = new byte[ivOrNonce.length + cipherText.length];
		System.arraycopy(ivOrNonce, 0, encryptedData, 0, ivOrNonce.length);
		System.arraycopy(cipherText, 0, encryptedData, ivOrNonce.length, cipherText.length);

		return handleSpecialChars.apply(Base64.getEncoder().encodeToString(encryptedData));
	}

	protected abstract int getIterations();

	protected abstract int getKeyLength();

	protected IvParameterSpec getIv(int bytes) {
		byte[] iv = new byte[bytes];
		secureRandom.nextBytes(iv);
		IvParameterSpec ivspec = new IvParameterSpec(iv);
		return ivspec;
	}

	@Override
	public String decode(String text) {
		if (text == null || text.trim().isEmpty()) {
			LOGGER.error("parameter can't be null or blank or spaces");
			return null;
		}

		String decoded = "";
		decoded = new String(Base64.getDecoder().decode(text.getBytes()), StandardCharsets.UTF_8);
		return decoded;
	}

	@Override
	public String generateHash(String text) {
		if (text == null || text.trim().isEmpty()) {
			LOGGER.error("parameter can't be null or blank or spaces");
			return null;
		}
		try {
			// Create a MessageDigest instance for SHA-256
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			// Perform the hash computation
			byte[] encodedhash = digest.digest(text.getBytes());

			// Convert byte array into a hexadecimal string
			StringBuilder hexString = new StringBuilder();
			for (byte b : encodedhash) {
				String hex = Integer.toHexString(0xff & b);
				if (hex.length() == 1) {
					hexString.append('0');
				}
				hexString.append(hex);
			}
			return hexString.toString();
		} catch (NoSuchAlgorithmException e) {
			LOGGER.error("Hashing failed: " + e.getMessage());
			throw new CustomEncryptionException("Hash generation failed:" + e.getMessage());
		}
	}

	protected abstract String doEncrypt(String plainText, Function<String, String> handleSpecialChars);

	protected abstract String doDecrypt(String cipherText, Function<String, String> handleSpecialChars);

	@Override
	public String encrypt(String strToEncrypt) {
		return doEncrypt(strToEncrypt, s -> s);
	}

	@Override
	public String decrypt(String strToDecrypt) {
		return doDecrypt(strToDecrypt, s -> s);
	}

	@Override
	public String encryptUrlSafe(String strToEncrypt) {
		return doEncrypt(strToEncrypt, s -> s.replace('+', '-').replace('/', '_'));
	}

	@Override
	public String decryptUrlSafe(String strToDecrypt) {
		return doDecrypt(strToDecrypt, s -> s.replace('-', '+').replace('_', '/'));
	}

	protected byte[] toBase64WithPadding(String input, int len) {
		if (input.length() < len) {
			throw new CustomEncryptionException("Invalid key - Length too small");
		}

		// Convert the input string to a base64 encoded string
		byte[] inputBytes = input.getBytes(StandardCharsets.UTF_8);

		// Extract the first 'n' bytes into another byte array
		byte[] resultBuffer = new byte[len];
		System.arraycopy(inputBytes, 0, resultBuffer, 0, len);

		return resultBuffer;
	}
}
