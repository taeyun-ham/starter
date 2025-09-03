package andalos.starter.application.user.provided;

import andalos.starter.domain.user.Admin;

public interface AdminFinder {
	Admin find(Long adminId);

	Admin findByEmail(String email);
}
