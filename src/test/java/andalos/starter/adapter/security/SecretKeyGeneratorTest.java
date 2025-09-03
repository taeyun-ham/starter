package andalos.starter.adapter.security;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SecretKeyGeneratorTest {

	@Test
	void generateSecretKey() {

		String secretKey = SecretKeyGenerator.generateSecretKey("Starter Secret @!# Test");
		System.out.println(secretKey);

		String secretKey2 = SecretKeyGenerator.generateSecretKey("Starter Secret @!# Test");
		System.out.println(secretKey2);

		assertThat(secretKey).isEqualTo(secretKey2);
	}
}
