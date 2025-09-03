package andalos.starter.domain.auth;

import java.util.Map;

import com.nimbusds.jwt.SignedJWT;

import jakarta.servlet.http.HttpServletRequest;

public interface TokenParser {

	String getSubject(String token, String secretKey);

	String resolveToken(HttpServletRequest request);

	void validateToken(String token, String secretKey);

	SignedJWT parseToken(String accessToken);

	Map<String, Object> getPayload(String accessToken);
}
