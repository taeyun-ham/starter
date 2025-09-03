package andalos.starter.application.auth.required;

import java.util.Optional;

import org.springframework.data.repository.Repository;

import andalos.starter.domain.auth.Token;

public interface TokenRepository extends Repository<Token, Long> {
	Token save(Token token);

	Optional<Token> findById(Long tokenId);

	Optional<Token> findByJti(String jti);
}
