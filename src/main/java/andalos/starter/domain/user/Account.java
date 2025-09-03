package andalos.starter.domain.user;

import static java.util.Objects.*;

import java.time.Instant;

import andalos.starter.domain.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "TB_ACCOUNT")
@Getter
@ToString(callSuper = true, exclude = "user")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account extends AbstractEntity {

	@Column(name = "PROVIDER", length = 100, nullable = false)
	private AccountProvider provider;

	@Column(name = "LOGIN_ID", nullable = false, length = 500)
	private String loginId;

	@Column(name = "PASSWORD")
	private String passwordHash;

	@Column(name = "LAST_LOGIN_AT")
	private Instant lastLoginAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USER_ID", referencedColumnName = "ID")
	private User user;

	static Account create(User user, PasswordEncoder passwordEncoder, String password) {
		Account account = new Account();
		account.provider = AccountProvider.EMAIL;
		account.loginId = requireNonNull(((Admin)user).getEmail().email());
		account.passwordHash = requireNonNull(passwordEncoder.encode(password));
		account.user = user;
		account.deleted = 0;
		return account;
	}

	static Account add(User user, AccountProvider provider, String loginId) {
		Account account = new Account();
		account.provider = provider;
		account.loginId = requireNonNull(loginId);
		account.deleted = 0;
		account.user = user;
		return account;
	}

	boolean verifyPassword(String password, PasswordEncoder passwordEncoder) {
		return passwordEncoder.matches(password, this.passwordHash);
	}

	void changePassword(String password, PasswordEncoder passwordEncoder) {
		this.passwordHash = requireNonNull(passwordEncoder.encode(password));
		this.lastModifiedAt = Instant.now();
	}
}
