package andalos.starter.application.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AdminLoginRequest(
	@NotBlank @Size(min = 8, max = 500) String loginId,
	@Size(min = 8, max = 100) String password) {
}
