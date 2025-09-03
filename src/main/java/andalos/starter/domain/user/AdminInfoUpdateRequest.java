package andalos.starter.domain.user;

import jakarta.validation.constraints.Size;

public record AdminInfoUpdateRequest(
	@Size(min = 5, max = 200) String firstName,
	@Size(max = 200) String lastName,
	@Size(min = 2, max = 100) String countryCode,
	@Size(min = 5, max = 100) String telNumber) {
}
