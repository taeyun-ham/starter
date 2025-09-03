package andalos.starter.adapter.security.filter;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import andalos.starter.application.auth.provided.TokenFinder;
import andalos.starter.domain.auth.TokenParser;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	@Value("${jwt.default.secret-key}")
	private String secretKey; // 32글자 이상

	@Value("${jwt.admin.secret-key}")
	private String adminSecretKey; // 32글자 이상

	private final TokenFinder tokenFinder;
	private final TokenParser tokenParser;

	@Override
	protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain) throws ServletException, IOException {
		try {
			String token = tokenParser.resolveToken(request);
			tokenParser.validateToken(token, secretKey);

			Authentication auth = tokenFinder.getAuthentication(token);
			SecurityContextHolder.getContext().setAuthentication(auth);
		} catch (AuthenticationCredentialsNotFoundException ae) {
			// skip
		} catch (ExpiredJwtException ee) {
			log.warn(ee.getMessage());
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "The token has expired.");
			return; // 다음 진행이 되지 않아야 401 로 응답됨.
		} catch (Exception e) {
			log.warn(e.getMessage());
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "The token is invalid.");
			return; // 다음 진행이 되지 않아야 401 로 응답됨.
		}

		filterChain.doFilter(request, response);
	}
}
