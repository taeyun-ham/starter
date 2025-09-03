package andalos.starter.application.auth.provided;

import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenProvider;

public interface TokenRegister {
	Token register(String subject, TokenProvider tokenProvider);
}
