package andalos.starter.adapter.webapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import andalos.starter.adapter.security.JwtTokenProvider;
import andalos.starter.adapter.webapi.dto.AdminAuthenticationResponse;
import andalos.starter.adapter.webapi.dto.AdminRegisterResponse;
import andalos.starter.application.user.dto.AdminLoginRequest;
import andalos.starter.application.user.provided.AdminRegister;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenProvider;
import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminRegisterRequest;
import andalos.starter.domain.user.PasswordEncoder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Validated
public class AdminApi {

	@Value("${jwt.admin.iss}")
	private String iss;

	@Value("${jwt.admin.aud}")
	private String aud;

	@Value("${jwt.admin.secret-key}")
	private String secretKey;

	@Value("${jwt.admin.access-exp-sec}")
	private Integer accessExpSec;

	@Value("${jwt.admin.refresh-exp-sec}")
	private Integer refreshExpSec;

	private final AdminRegister adminRegister;
	private final PasswordEncoder securePasswordEncoder;

	@PostMapping("/api/admin/register")
	public AdminRegisterResponse register(@RequestBody @Valid AdminRegisterRequest request) {
		Admin admin = adminRegister.register(request);
		return AdminRegisterResponse.of(admin);
	}

	@PostMapping("/api/admin/login")
	public AdminAuthenticationResponse login(@RequestBody @Valid AdminLoginRequest request) {
		TokenProvider tokenProvider = new JwtTokenProvider(secretKey, iss, aud, "authentication", accessExpSec,
			refreshExpSec);
		Token token = adminRegister.login(securePasswordEncoder, request, tokenProvider);
		return AdminAuthenticationResponse.of(token);
	}
}
