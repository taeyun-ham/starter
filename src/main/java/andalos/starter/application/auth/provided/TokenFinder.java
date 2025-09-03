package andalos.starter.application.auth.provided;

import org.springframework.security.core.Authentication;

public interface TokenFinder {
	Authentication getAuthentication(String accessToken);
}
