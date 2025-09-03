package andalos.starter.application.user.required;

import java.util.Optional;

import org.springframework.data.repository.Repository;

import andalos.starter.domain.shared.Email;
import andalos.starter.domain.user.Admin;

public interface AdminRepository extends Repository<Admin, Long> {
	Admin save(Admin admin);

	Optional<Admin> findById(Long adminId);

	Optional<Admin> findByEmail(Email email);
}
