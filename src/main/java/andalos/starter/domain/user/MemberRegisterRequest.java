package andalos.starter.domain.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record MemberRegisterRequest(
	@Email String email,
	@Size(min = 5, max = 100) String name,
	@Size(min = 8, max = 200) String password) {
}
