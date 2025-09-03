package andalos.starter.adapter.security;

import java.security.Key;
import java.text.ParseException;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Component;

import com.nimbusds.jwt.SignedJWT;

import andalos.starter.domain.auth.TokenParser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtTokenParser implements TokenParser {

	private static Key getKey(String secretKey) {
		return Keys.hmacShaKeyFor(secretKey.getBytes());
	}

	@Override
	public String getSubject(String token, String secretKey) {
		SecretKey key = (SecretKey)getKey(secretKey);
		return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
	}

	@Override
	public String resolveToken(HttpServletRequest request) {
		String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authorization == null) {
			throw new AuthenticationCredentialsNotFoundException("The request header does not contain Authorization.");
		}
		return authorization.split(" ")[1].trim();
	}

	@Override
	public void validateToken(String token, String secretKey) {
		SecretKey key = (SecretKey)getKey(secretKey);
		Jws<Claims> claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
		claims.getPayload().getExpiration();
	}

	@Override
	public SignedJWT parseToken(String accessToken) {
		SignedJWT signedJWT;
		try {
			signedJWT = SignedJWT.parse(accessToken);
		} catch (ParseException e) {
			throw new AuthenticationCredentialsNotFoundException("Invalid access token.");
			// log.error("Invalid Parse Token Exception. : ", e.getMessage());
			// throw new InternalServerErrorException(MessageConstant.MESSAGE_ERROR_INTERNAL_SERVER_ERROR);
		}
		return signedJWT;
	}

	@Override
	public Map<String, Object> getPayload(String accessToken) {
		try {
			SignedJWT jwt = parseToken(accessToken);
			return jwt.getPayload().toJSONObject();
		} catch (Exception e) {
			throw new AuthenticationCredentialsNotFoundException(e.getMessage());
			// throw new BadRequestException("Invalid JWT Token.");
		}
	}
}
