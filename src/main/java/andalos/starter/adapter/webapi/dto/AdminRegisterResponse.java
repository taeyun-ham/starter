package andalos.starter.adapter.webapi.dto;

import java.io.Serializable;
import java.time.Instant;

import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminStatus;

public record AdminRegisterResponse(Long id, String firstName, String lastName, String countryCode, String telNumber,
									Instant regAt, Instant leaveAt, String email, AdminStatus statusCode,
									Instant approvedAt) implements Serializable {
	public static AdminRegisterResponse of(Admin admin) {
		return new AdminRegisterResponse(admin.getId(), admin.getFirstName(), admin.getLastName(),
			admin.getCountryCode(),
			admin.getTelNumber(),
			admin.getRegAt(), admin.getLeaveAt(), admin.getEmail().email(), admin.getStatusCode(),
			admin.getApprovedAt());
	}
}
