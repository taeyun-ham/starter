package andalos.starter.application.auth;

import java.util.Map;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import andalos.starter.application.auth.provided.TokenFinder;
import andalos.starter.application.auth.required.TokenRepository;
import andalos.starter.application.user.dto.UserDetailsDto;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenParser;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@Validated
@RequiredArgsConstructor
public class AuthenticationQueryService implements TokenFinder, UserDetailsService {
	private final TokenRepository tokenRepository;
	private final TokenParser tokenParser;

	@Override
	public UserDetails loadUserByUsername(String accessToken) throws UsernameNotFoundException {
		Map<String, Object> payload = tokenParser.getPayload(accessToken);
		Token token = tokenRepository.findByJti(payload.get("jti").toString())
			.orElseThrow(() -> new IllegalArgumentException("Token not found"));
		return new UserDetailsDto(token.getSubject(), "ADMIN");
	}

	public Authentication getAuthentication(String accessToken) {
		// todo 차후 redis 에서 조회하는 방식으로 변경.
		// tb_token 에서 username 으로 조회 (id)

		UserDetails userDetails = loadUserByUsername(accessToken);
		return new UsernamePasswordAuthenticationToken(userDetails, accessToken, userDetails.getAuthorities());
	}
}
