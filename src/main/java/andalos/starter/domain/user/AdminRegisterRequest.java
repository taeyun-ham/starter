package andalos.starter.domain.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminRegisterRequest(
	@NotBlank @Size(min = 5, max = 200) String firstName,
	@Size(max = 200) String lastName,
	@Email String email,
	@Size(min = 8, max = 100) String password,
	@Size(min = 2, max = 100) String countryCode,
	@Size(min = 5, max = 100) String telNumber) {
}
