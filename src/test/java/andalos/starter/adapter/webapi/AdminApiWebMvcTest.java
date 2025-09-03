package andalos.starter.adapter.webapi;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.fasterxml.jackson.databind.ObjectMapper;

import andalos.starter.application.auth.provided.TokenFinder;
import andalos.starter.application.auth.provided.TokenRegister;
import andalos.starter.application.user.dto.AdminLoginRequest;
import andalos.starter.application.user.provided.AdminRegister;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenFixture;
import andalos.starter.domain.auth.TokenParser;
import andalos.starter.domain.auth.TokenProvider;
import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminFixture;
import andalos.starter.domain.user.AdminRegisterRequest;
import lombok.RequiredArgsConstructor;

// WebMvcTest - Web Adapter 영역만 테스트
// SpringBootTest - Api 전체를 테스트
@WebMvcTest(AdminApi.class)
@RequiredArgsConstructor
class AdminApiWebMvcTest {
	@MockitoBean
	AdminRegister adminRegister;

	@MockitoBean
	@Qualifier("authenticationQueryService")
	TokenFinder tokenFinder;

	@MockitoBean
	TokenParser tokenParser;

	@MockitoBean
	final TokenRegister tokenRegister;

	@Value("${jwt.admin.secret-key}")
	private String secretKey; // 32글자 이상

	// String token = tokenParser.resolveToken(request);
	// 		tokenParser.validateToken(token, secretKey);
	//
	// Authentication auth = tokenFinder.getAuthentication(token);
	// 		SecurityContextHolder.getContext().setAuthentication(auth);

	final MockMvcTester mvcTester;
	final ObjectMapper objectMapper;

	void register() throws Exception {
		Admin admin = AdminFixture.createAdmin(1L);

		TokenProvider tokenProvider = TokenFixture.getTokenCreator(secretKey);
		AdminLoginRequest adminLoginRequest = TokenFixture.createAdminLoginRequest();
		assert admin.getId() != null;
		Token token = tokenRegister.register(admin.getId().toString(), tokenProvider);

		when(tokenParser.resolveToken(any())).thenReturn(token.getAccessToken());
		doNothing().when(tokenParser).validateToken(any(), any());
		when(tokenFinder.getAuthentication(any()));
		when(adminRegister.register(any())).thenReturn(admin);

		AdminRegisterRequest request = AdminFixture.createAdminRegisterRequest();
		String json = objectMapper.writeValueAsString(request);

		assertThat(
			mvcTester.post().uri("/api/admin/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(json))
			.hasStatusOk()
			.bodyJson()
			.extractingPath("$.id").isEqualTo(admin.getId());

		verify(adminRegister).register(request);
	}
}
