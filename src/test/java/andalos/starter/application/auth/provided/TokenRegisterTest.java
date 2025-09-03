package andalos.starter.application.auth.provided;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenFixture;
import andalos.starter.domain.auth.TokenProvider;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
class TokenRegisterTest {

	@Autowired
	TokenRegister tokenRegister;

	@Test
	void register() {

		TokenProvider tokenProvider = TokenFixture.getTokenCreator();
		Token token = tokenRegister.register("subject", tokenProvider);

		assertThat(token.getId()).isNotNull();
		assertThat(token.getSubject()).isEqualTo("subject");
	}
}
