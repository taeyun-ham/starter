package andalos.starter.adapter.webapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import andalos.starter.domain.auth.Token;

public record AdminAuthenticationResponse(
	@JsonProperty("access_token") String accessToken,
	@JsonProperty("token_type") String tokenType,
	@JsonProperty("expires_in") long expiresIn,
	@JsonProperty("refresh_token") String refreshToken,
	String scope) {
	public static AdminAuthenticationResponse of(Token token) {
		return new AdminAuthenticationResponse(token.getAccessToken(), token.getTokenType(), token.getExpiresIn(),
			token.getRefreshToken(), token.getScope());
	}
}
