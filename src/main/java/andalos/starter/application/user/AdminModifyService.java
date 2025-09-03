package andalos.starter.application.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import andalos.starter.application.auth.provided.TokenRegister;
import andalos.starter.application.user.dto.AdminLoginRequest;
import andalos.starter.application.user.provided.AdminFinder;
import andalos.starter.application.user.provided.AdminRegister;
import andalos.starter.application.user.required.AdminRepository;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenProvider;
import andalos.starter.domain.shared.Email;
import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminInfoUpdateRequest;
import andalos.starter.domain.user.AdminRegisterRequest;
import andalos.starter.domain.user.DuplicateEmailException;
import andalos.starter.domain.user.PasswordEncoder;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@Validated
@RequiredArgsConstructor
public class AdminModifyService implements AdminRegister {
	private final AdminRepository adminRepository;
	private final PasswordEncoder passwordEncoder;
	private final AdminFinder adminFinder;
	private final TokenRegister tokenRegister;

	@Override
	public Admin register(AdminRegisterRequest request) {
		// email check
		checkDuplicateEmail(request);

		// register
		Admin admin = Admin.register(request, passwordEncoder);

		// repository
		adminRepository.save(admin);

		return admin;
	}

	private void checkDuplicateEmail(AdminRegisterRequest request) {
		if (adminRepository.findByEmail(new Email(request.email())).isPresent()) {
			throw new DuplicateEmailException("Duplicated Email : " + request.email());
		}
	}

	@Override
	public Admin approve(Long adminId) {
		Admin admin = adminFinder.find(adminId);

		admin.approve();

		return adminRepository.save(admin);
	}

	@Override
	public Admin suspend(Long adminId) {
		Admin admin = adminFinder.find(adminId);

		admin.suspend();

		return adminRepository.save(admin);
	}

	@Override
	public Admin terminate(Long adminId) {
		Admin admin = adminFinder.find(adminId);

		admin.terminate();

		return adminRepository.save(admin);
	}

	@Override
	public Admin updateInfo(Long adminId, AdminInfoUpdateRequest request) {
		Admin admin = adminFinder.find(adminId);

		admin.updateInfo(request);

		return adminRepository.save(admin);
	}

	@Override
	public Token login(PasswordEncoder passwordEncoder, AdminLoginRequest request, TokenProvider tokenProvider) {

		Admin admin = adminFinder.findByEmail(request.loginId());
		admin.authenticateAccountByEmail(request.password(), passwordEncoder);

		assert admin.getId() != null;
		return tokenRegister.register(admin.getId().toString(), tokenProvider);
	}
}
