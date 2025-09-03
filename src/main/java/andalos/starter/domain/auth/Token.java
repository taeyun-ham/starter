package andalos.starter.domain.auth;

import static java.util.Objects.*;

import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "TB_TOKEN", uniqueConstraints = {
	@UniqueConstraint(name = "UK_JTI", columnNames = "JTI")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Token {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Getter(onMethod_ = {@Nullable})
	@Column(name = "ID")
	protected Long id;

	@Column(name = "JTI", length = 200, nullable = false)
	protected String jti;

	@Column(name = "TOKEN_TYPE", length = 100, nullable = false)
	protected String tokenType;

	@Column(name = "ISSUER", length = 200, nullable = false)
	protected String issuer;

	@Column(name = "AUDIENCE", length = 200, nullable = false)
	protected String audience;

	@Column(name = "SUBJECT", length = 200, nullable = false)
	protected String subject;

	@Column(name = "EXPIRES_IN", nullable = false)
	protected Long expiresIn;

	@Column(name = "SCOPE", length = 200)
	protected String scope;

	@Column(name = "ACCESS_TOKEN", length = 1000)
	protected String accessToken;

	@Column(name = "REFRESH_TOKEN", length = 1000)
	protected String refreshToken;

	@Column(name = "DELETED")
	protected Integer deleted = 0;

	public static Token register(String subject, TokenProvider tokenProvider) {
		Token token = new Token();

		token.issuer = requireNonNull(tokenProvider.issuer());
		token.audience = requireNonNull(tokenProvider.audience());
		token.subject = requireNonNull(subject);
		token.scope = tokenProvider.scope();
		token.tokenType = tokenProvider.tokenType();
		token.accessToken = tokenProvider.createAccessToken(subject, tokenProvider.scope());
		token.expiresIn = tokenProvider.expiresIn();
		token.refreshToken = tokenProvider.createRefreshToken();
		token.jti = tokenProvider.jti();

		return token;
	}
}
