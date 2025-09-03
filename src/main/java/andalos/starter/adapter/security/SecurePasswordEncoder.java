package andalos.starter.adapter.security;

import org.springframework.context.annotation.Fallback;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import andalos.starter.domain.user.PasswordEncoder;

@Component
@Fallback
public class SecurePasswordEncoder implements PasswordEncoder {
	private final BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

	@Override
	public String encode(String password) {
		return bCryptPasswordEncoder.encode(password);
	}

	@Override
	public boolean matches(String password, String passwordHash) {
		return bCryptPasswordEncoder.matches(password, passwordHash);
	}
}
