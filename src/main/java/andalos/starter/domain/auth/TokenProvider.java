package andalos.starter.domain.auth;

public interface TokenProvider {
	String createAccessToken(String sub, String scope);

	String createRefreshToken();

	Long expiresIn();

	String issuer();

	String audience();

	String jti();

	String tokenType();

	String scope();
}
