package andalos.starter.application.auth.provided;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import andalos.starter.application.user.dto.AdminLoginRequest;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenFixture;
import andalos.starter.domain.auth.TokenProvider;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
class TokenFinderTest {

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private TokenFinder tokenFinder;

	@Autowired
	private TokenRegister tokenRegister;

	@Test
	void findToken() {
		TokenProvider tokenProvider = TokenFixture.getTokenCreator();
		AdminLoginRequest adminLoginRequest = TokenFixture.createAdminLoginRequest();

		Token token = tokenRegister.register("subject", tokenProvider);
		entityManager.flush();
		entityManager.clear();

		Authentication authentication = tokenFinder.getAuthentication(token.getAccessToken());
		UserDetails userDetails = (UserDetails)authentication.getPrincipal();
		assertThat(userDetails.getUsername()).isEqualTo(token.getSubject());
	}
}
