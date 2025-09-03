package andalos.starter.application.auth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import andalos.starter.application.auth.provided.TokenRegister;
import andalos.starter.application.auth.required.TokenRepository;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenProvider;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@Validated
@RequiredArgsConstructor
public class AuthenticationModifyService implements TokenRegister {
	private final TokenRepository tokenRepository;

	@Override
	public Token register(String subject, TokenProvider tokenProvider) {
		Token token = Token.register(subject, tokenProvider);
		return tokenRepository.save(token);
	}
}
