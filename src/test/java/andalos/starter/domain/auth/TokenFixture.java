package andalos.starter.domain.auth;

import andalos.starter.adapter.security.JwtTokenProvider;
import andalos.starter.adapter.security.SecretKeyGenerator;
import andalos.starter.application.user.dto.AdminLoginRequest;

public class TokenFixture {
	public static AdminLoginRequest createAdminLoginRequest() {
		return new AdminLoginRequest("taeyun8.ham@gmail.com", "test12345");
	}

	public static TokenProvider getTokenCreator() {
		return new JwtTokenProvider(SecretKeyGenerator.generateSecretKey(), "issuer", "audience", "login", 3600,
			1209600);
	}

	public static TokenProvider getTokenCreator(String secretKey) {
		return new JwtTokenProvider(secretKey, "issuer", "audience", "login", 3600, 1209600);
	}
}
