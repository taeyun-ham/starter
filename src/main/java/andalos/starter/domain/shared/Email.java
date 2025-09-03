package andalos.starter.domain.shared;

import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Email class 의 Class
 * 'Email' should have [public, protected] no-arg constructor' 오류는 무시해도 된다.
 * @param email
 */
@Embeddable
public record Email(@Column(name = "EMAIL", length = 150, nullable = false) String email) {

	private static final Pattern EMAIL_PATTERN =
		Pattern.compile("^[a-zA-z0-9_+&*-]+(?:\\.[a-zA-z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");

	// 생성자 (파라메터가 필요없음)
	public Email {
		if (!EMAIL_PATTERN.matcher(email).matches()) {
			throw new IllegalArgumentException("Invalid email format [" + email + "]");
		}
	}
}
