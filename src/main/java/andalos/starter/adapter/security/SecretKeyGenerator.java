package andalos.starter.adapter.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class SecretKeyGenerator {
	public static String generateSecretKey() {
		KeyGenerator keyGen = null;
		try {
			keyGen = KeyGenerator.getInstance("HmacSHA256");
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		}
		keyGen.init(256); // 256비트 키
		SecretKey secretKey = keyGen.generateKey();

		// Base64 인코딩된 문자열로 출력
		return Base64.getEncoder().encodeToString(secretKey.getEncoded());
	}

	public static String generateSecretKey(String seed) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(seed.getBytes(StandardCharsets.UTF_8));

			// hash는 항상 256bit (32바이트)
			return Base64.getEncoder().encodeToString(hash);
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("SHA-256 not supported", e);
		}
	}
}
