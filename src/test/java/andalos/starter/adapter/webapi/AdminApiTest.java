package andalos.starter.adapter.webapi;

import static andalos.starter.AssertThatUtils.*;
import static org.assertj.core.api.Assertions.*;

import java.io.UnsupportedEncodingException;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import andalos.starter.adapter.security.JwtTokenParser;
import andalos.starter.adapter.webapi.dto.AdminAuthenticationResponse;
import andalos.starter.adapter.webapi.dto.AdminRegisterResponse;
import andalos.starter.application.auth.provided.TokenRegister;
import andalos.starter.application.user.dto.AdminLoginRequest;
import andalos.starter.application.user.provided.AdminRegister;
import andalos.starter.application.user.required.AdminRepository;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenFixture;
import andalos.starter.domain.auth.TokenParser;
import andalos.starter.domain.auth.TokenProvider;
import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminFixture;
import andalos.starter.domain.user.AdminRegisterRequest;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@SpringBootTest
@AutoConfigureMockMvc  // MockMvcTester 를 사용하기 위해
@Transactional
@RequiredArgsConstructor
class AdminApiTest {
	final MockMvcTester mvcTester;
	final ObjectMapper objectMapper;
	@Autowired
	final AdminRepository adminRepository;
	@Autowired
	final AdminRegister adminRegister;
	@Autowired
	final TokenRegister tokenRegister;
	@Autowired
	private EntityManager entityManager;

	@Value("${jwt.admin.secret-key}")
	private String secretKey; // 32글자 이상

	@Test
	void register() throws Exception {
		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		AdminRegisterRequest request = AdminFixture.createAdminRegisterRequest2();
		String json = objectMapper.writeValueAsString(request);

		TokenProvider tokenProvider = TokenFixture.getTokenCreator(secretKey);
		assert admin.getId() != null;
		Token token = tokenRegister.register(admin.getId().toString(), tokenProvider);

		MvcTestResult result = mvcTester.post()
			.uri("/api/admin/register")
			.contentType(MediaType.APPLICATION_JSON)
			.header(HttpHeaders.AUTHORIZATION, "Bearer ".concat(token.getAccessToken()))
			.content(json).exchange();

		assertThat(result)
			.hasStatusOk()
			.bodyJson()
			.hasPathSatisfying("$.id", notNull())
			.hasPathSatisfying("$.firstName", equalsTo(request));

		AdminRegisterResponse adminRegisterResponse = objectMapper.readValue(result.getResponse().getContentAsString(),
			AdminRegisterResponse.class);

		Admin admin2 = adminRepository.findById(adminRegisterResponse.id()).orElseThrow();

		assertThat(admin2.getFirstName()).isEqualTo(adminRegisterResponse.firstName());
		assertThat(admin2.getLastName()).isEqualTo(adminRegisterResponse.lastName());
	}

	@Test
	void duplicateEmail() throws JsonProcessingException {
		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		AdminRegisterRequest request = AdminFixture.createAdminRegisterRequest();
		String json = objectMapper.writeValueAsString(request);

		TokenProvider tokenProvider = TokenFixture.getTokenCreator(secretKey);
		assert admin.getId() != null;
		Token token = tokenRegister.register(admin.getId().toString(), tokenProvider);

		MvcTestResult result = mvcTester.post()
			.uri("/api/admin/register")
			.contentType(MediaType.APPLICATION_JSON)
			.header(HttpHeaders.AUTHORIZATION, "Bearer ".concat(token.getAccessToken()))
			.content(json).exchange();

		assertThat(result)
			.apply(MockMvcResultHandlers.print())
			.hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void loginFails() throws JsonProcessingException {

		adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		AdminLoginRequest request = TokenFixture.createAdminLoginRequest();
		String json = objectMapper.writeValueAsString(request);

		MvcTestResult result = mvcTester.post()
			.uri("/api/admin/login")
			.contentType(MediaType.APPLICATION_JSON)
			.content(json).exchange();

		assertThat(result)
			.apply(MockMvcResultHandlers.print())
			.hasStatus(HttpStatus.FORBIDDEN);
	}

	@Test
	void login() throws JsonProcessingException, UnsupportedEncodingException {

		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());
		admin = adminRegister.approve(admin.getId());
		entityManager.flush();
		entityManager.clear();

		AdminLoginRequest request = TokenFixture.createAdminLoginRequest();
		String json = objectMapper.writeValueAsString(request);

		MvcTestResult result = mvcTester.post()
			.uri("/api/admin/login")
			.contentType(MediaType.APPLICATION_JSON)
			.content(json).exchange();

		assertThat(result)
			.apply(MockMvcResultHandlers.print())
			.hasStatus(HttpStatus.OK);

		AdminAuthenticationResponse adminAuthenticationResponse = objectMapper.readValue(
			result.getResponse().getContentAsString(),
			AdminAuthenticationResponse.class);

		TokenParser tokenParser = new JwtTokenParser();
		Map<String, Object> payload = tokenParser.getPayload(adminAuthenticationResponse.accessToken());

		assert admin.getId() != null;
		assertThat(payload.get("sub")).isEqualTo(admin.getId().toString());

	}

	@Test
	void loginNotFoundFails() throws JsonProcessingException {

		adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		AdminLoginRequest request = new AdminLoginRequest("taeyun8.ham2@gmail.com", "test12345");
		String json = objectMapper.writeValueAsString(request);

		MvcTestResult result = mvcTester.post()
			.uri("/api/admin/login")
			.contentType(MediaType.APPLICATION_JSON)
			.content(json).exchange();

		assertThat(result)
			.apply(MockMvcResultHandlers.print())
			.hasStatus(HttpStatus.BAD_REQUEST);
	}
}
