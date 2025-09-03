package andalos.starter.application.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import andalos.starter.application.user.provided.AdminFinder;
import andalos.starter.application.user.required.AdminRepository;
import andalos.starter.domain.shared.Email;
import andalos.starter.domain.user.Admin;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@Validated
@RequiredArgsConstructor
public class AdminQueryService implements AdminFinder {
	private final AdminRepository adminRepository;

	@Override
	public Admin find(Long adminId) {
		return adminRepository.findById(adminId).orElseThrow(() -> new IllegalArgumentException("Admin not found"));
	}

	@Override
	public Admin findByEmail(String email) {
		return adminRepository.findByEmail(new Email(email))
			.orElseThrow(() -> new IllegalArgumentException("Admin not found"));
	}
}
