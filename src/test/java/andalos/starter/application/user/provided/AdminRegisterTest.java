package andalos.starter.application.user.provided;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import andalos.starter.adapter.security.SecurePasswordEncoder;
import andalos.starter.application.user.dto.AdminLoginRequest;
import andalos.starter.domain.auth.Token;
import andalos.starter.domain.auth.TokenFixture;
import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminFixture;
import andalos.starter.domain.user.AdminRegisterRequest;
import andalos.starter.domain.user.AdminStatus;
import andalos.starter.domain.user.DuplicateEmailException;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;

@SpringBootTest
@Transactional
class AdminRegisterTest {

	@Autowired
	AdminRegister adminRegister;

	@Autowired
	EntityManager entityManager;

	@Autowired
	SecurePasswordEncoder securePasswordEncoder;

	@Test
	void register() {
		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());

		assertThat(admin.getId()).isNotNull();
		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.PENDING);
		assertThat(admin.getAccounts().size()).isEqualTo(1);
	}

	@Test
	void registerFailed() {
		adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		assertThatThrownBy(() -> adminRegister.register(AdminFixture.createAdminRegisterRequest())).isInstanceOf(
			DuplicateEmailException.class);
	}

	@Test
	void duplicateEmailFails() {
		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());

		assertThatThrownBy(() -> adminRegister.register(AdminFixture.createAdminRegisterRequest())).isInstanceOf(
			DuplicateEmailException.class);
	}

	@Test
	void approve() {
		Admin admin = registerAdmin();

		admin = adminRegister.approve(admin.getId());
		entityManager.flush();

		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.APPROVED);
		assertThat(admin.getApprovedAt()).isNotNull();
	}

	@Test
	void suspend() {
		Admin admin = registerAdmin();

		admin = adminRegister.suspend(admin.getId());
		entityManager.flush();

		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.SUSPENDED);
	}

	@Test
	void terminated() {
		Admin admin = registerAdmin();

		admin = adminRegister.approve(admin.getId());
		entityManager.flush();

		admin = adminRegister.terminate(admin.getId());

		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.TERMINATED);
		assertThat(admin.getLeaveAt()).isNotNull();
	}

	@Test
	void terminatedFails() {
		Admin admin = registerAdmin();

		assertThatThrownBy(() -> adminRegister.terminate(admin.getId())).isInstanceOf(IllegalStateException.class);
	}

	private Admin registerAdmin() {
		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();
		return admin;
	}

	@Test
	void updateInfo() {

		Admin admin = registerAdmin();

		admin = adminRegister.approve(admin.getId());
		admin = adminRegister.updateInfo(admin.getId(), AdminFixture.adminInfoUpdateRequest());

		assertThat(admin.getApprovedAt()).isNotNull();
		assertThat(admin.getFirstName()).isEqualTo("Taeyun2");
	}

	@Test
	void adminRegisterRequestFails() {
		checkValidation(
			new AdminRegisterRequest("Ta", "Ham", "taeyun8.ham@gmail.com", "test12345", "KR", "010-3523-3696"));
		checkValidation(
			new AdminRegisterRequest("Taeyun", "Ham", "taeyun8.hamgmail.com", "test12345", "KR", "010-3523-3696"));
		checkValidation(
			new AdminRegisterRequest(null, "Ham", "taeyun8.ham@gmail.com", "test12345", "KR", "010-3523-3696"));
	}

	private void checkValidation(AdminRegisterRequest request) {
		assertThatThrownBy(() -> adminRegister.register(request)).isInstanceOf(ConstraintViolationException.class)
			.satisfies(ex -> System.out.println(ex.getMessage()));
		;

	}

	private void checkValidation2(AdminRegisterRequest request) {
		adminRegister.register(request);
	}

	@Test
	void login() {

		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		admin = adminRegister.approve(admin.getId());

		assertThat(admin.getAccounts().size()).isEqualTo(1);

		entityManager.flush();
		entityManager.clear();

		Token token = adminRegister.login(securePasswordEncoder, TokenFixture.createAdminLoginRequest(),
			TokenFixture.getTokenCreator());

		System.out.println(token.getAccessToken());

		assertThat(token.getAccessToken()).isNotNull();
		assertThat(token.getRefreshToken()).isNotNull();
		assertThat(token.getExpiresIn()).isNotNull();
		assertThat(token.getScope()).isNotNull();
		assertThat(token.getIssuer()).isEqualTo("issuer");
	}

	@Test
	void loginFails() {

		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		admin = adminRegister.approve(admin.getId());

		assertThat(admin.getAccounts().size()).isEqualTo(1);

		entityManager.flush();
		entityManager.clear();

		assertThatThrownBy(() -> adminRegister.login(securePasswordEncoder,
			new AdminLoginRequest("taeyun8.ham2@gmail.com", "test12345"),
			TokenFixture.getTokenCreator())).isInstanceOf(IllegalArgumentException.class);

	}
}
