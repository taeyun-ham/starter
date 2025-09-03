package andalos.starter.domain.auth;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import andalos.starter.application.user.dto.AdminLoginRequest;

class TokenTest {

	Token token;
	TokenProvider tokenProvider;
	AdminLoginRequest adminLoginRequest;

	@Test
	void register() {
		tokenProvider = TokenFixture.getTokenCreator();
		adminLoginRequest = TokenFixture.createAdminLoginRequest();
		token = Token.register("subject", tokenProvider);

		assertThat(token.getIssuer()).isEqualTo("issuer");
		assertThat(token.getAudience()).isEqualTo("audience");
		assertThat(token.getSubject()).isEqualTo("subject");
		assertThat(token.getScope()).isEqualTo("login");
	}

	// @Test
	// void registerFailed() {
	// 	tokenFactory = new DefaultTokenFactory(SecretKeyGenerator.generateSecretKey(), "issuer", "audience");
	// 	tokenRegisterRequest = new TokenRegisterRequest("issuer", "audience", "subject", "scope", 3200, 126000);
	// 	token = Token.register(tokenRegisterRequest, tokenFactory);
	//
	// 	assertThat(token.getIssuer()).isEqualTo("issuer");
	// 	assertThat(token.getAudience()).isEqualTo("audience");
	// 	assertThat(token.getSubject()).isEqualTo("subject");
	// 	assertThat(token.getScope()).isEqualTo("scope");
	// }
}
