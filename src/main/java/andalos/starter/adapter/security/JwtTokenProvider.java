package andalos.starter.adapter.security;

import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import andalos.starter.domain.auth.TokenProvider;
import de.huxhorn.sulky.ulid.ULID;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtTokenProvider implements TokenProvider {

	private final String secretKey;
	private final String iss;
	private final String aud;
	private String sub;
	private String scope;

	private final Integer accessExpSec;
	private final Integer refreshExpSec;
	private Date expiredDate;

	private final ULID ulid = new ULID();
	private String jti;

	public JwtTokenProvider(String secretKey, String iss, String aud, String scope, Integer accessExpSec,
		Integer refreshExpSec) {
		this.secretKey = secretKey;
		this.iss = iss;
		this.aud = aud;
		this.scope = scope;
		this.accessExpSec = accessExpSec;
		this.refreshExpSec = refreshExpSec;
	}

	@Override
	public String createAccessToken(String sub, String scope) {
		this.sub = sub;
		this.scope = scope;
		this.jti = ulid.nextULID();
		Duration duration = Duration.ofSeconds(accessExpSec);
		expiredDate = Date.from(Instant.now().plus(duration));

		Map<String, Object> claims = this.accessTokenClaimMap();
		claims.put("jti", this.jti);

		Date now = new Date();
		return Jwts.builder()
			.claims(claims)
			.issuedAt(now)
			.expiration(expiredDate)
			.signWith(getKey(secretKey))
			.compact();
	}

	@Override
	public String createRefreshToken() {
		Duration duration = Duration.ofSeconds(refreshExpSec);
		expiredDate = Date.from(Instant.now().plus(duration));

		Map<String, Object> claims = this.refreshTokenClaimMap();
		claims.put("jti", this.jti);

		Date now = new Date();
		return Jwts.builder()
			.claims(claims)
			.issuedAt(now)
			.expiration(expiredDate)
			.signWith(getKey(secretKey))
			.compact();
	}

	private Map<String, Object> accessTokenClaimMap() {
		Map<String, Object> claims = new HashMap<>();
		claims.put("iss", this.iss);
		claims.put("sub", this.sub);
		claims.put("aud", this.aud);
		claims.put("exp", expiredDate);
		claims.put("lat", Date.from(Instant.now()));
		claims.put("scope", scope);
		return claims;
	}

	private Map<String, Object> refreshTokenClaimMap() {
		Map<String, Object> claims = new HashMap<>();
		claims.put("iss", this.iss);
		claims.put("sub", this.sub);
		claims.put("lat", Date.from(Instant.now()));
		claims.put("exp", expiredDate);
		claims.put("type", "refresh");
		return claims;
	}

	private static Key getKey(String secretKey) {
		return Keys.hmacShaKeyFor(secretKey.getBytes());
	}

	public Long expiresIn() {
		return expiredDate.toInstant().getEpochSecond();
	}

	@Override
	public String issuer() {
		return this.iss;
	}

	@Override
	public String audience() {
		return this.aud;
	}

	@Override
	public String jti() {
		return this.jti;
	}

	@Override
	public String tokenType() {
		return "Bearer";
	}

	@Override
	public String scope() {
		return this.scope;
	}
}
