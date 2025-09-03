package andalos.starter.domain.auth;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import java.util.Map;

import org.junit.jupiter.api.Test;

import andalos.starter.adapter.security.JwtTokenParser;
import andalos.starter.adapter.security.JwtTokenProvider;
import andalos.starter.adapter.security.SecretKeyGenerator;

class TokenProviderTest {

	@Test
	void createAccessToken2() {
		String secretKey = SecretKeyGenerator.generateSecretKey("Starter Secret @!# Test");
		System.out.println(secretKey);

		TokenProvider tokenProvider = new JwtTokenProvider(secretKey, "taeyun-iss", "taeyun-aub", "login", 3600,
			1209600);
		TokenParser tokenParser = new JwtTokenParser();
		String accessToken = tokenProvider.createAccessToken("admin-1", "authentication");

		System.out.println(accessToken);
		assertThat(tokenParser.getSubject(accessToken, secretKey)).isEqualTo("admin-1");

		Map<String, Object> payload = tokenParser.getPayload(accessToken);
		System.out.println(payload);
		assertThat("taeyun-iss").isEqualTo(payload.get("iss"));
	}
}
