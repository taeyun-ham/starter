package andalos.starter.application.user.provided;

import andalos.starter.application.user.dto.AdminLoginRequest;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenProvider;
import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminInfoUpdateRequest;
import andalos.starter.domain.user.AdminRegisterRequest;
import andalos.starter.domain.user.PasswordEncoder;
import jakarta.validation.Valid;

public interface AdminRegister {
	Admin register(@Valid AdminRegisterRequest request);

	Admin approve(Long adminId);

	Admin suspend(Long adminId);

	Admin terminate(Long adminId);

	Admin updateInfo(Long adminId, @Valid AdminInfoUpdateRequest request);

	Token login(PasswordEncoder passwordEncoder, AdminLoginRequest request, TokenProvider tokenProvider);
}
