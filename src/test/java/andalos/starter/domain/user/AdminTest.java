package andalos.starter.domain.user;

import static andalos.starter.domain.user.AdminFixture.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdminTest {
	Admin admin;
	PasswordEncoder passwordEncoder;

	@BeforeEach
	void setUp() {
		passwordEncoder = createPasswordEncoder();
		admin = Admin.register(createAdminRegisterRequest(), passwordEncoder);
	}

	@Test
	void register() {
		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.PENDING);
		//assertThat(admin.getCreatedAt()).isNotNull();
	}

	@Test
	void validation() {
		assertThatThrownBy(
			() -> Admin.register(createAdminRegisterRequestForValidation(), passwordEncoder)).isInstanceOf(
			IllegalArgumentException.class);

	}

	@Test
	void approve() {
		admin.approve();

		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.APPROVED);
	}

	@Test
	void approveFailed() {
		admin.approve();

		System.out.println(admin);
		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.APPROVED);
		assertThatThrownBy(() -> admin.approve()).isInstanceOf(
			IllegalStateException.class);
	}

	@Test
	void suspend() {
		admin.suspend();

		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.SUSPENDED);
	}

	@Test
	void suspendFailed() {
		admin.approve();

		assertThatThrownBy(() -> admin.suspend()).isInstanceOf(
			IllegalStateException.class);
	}

	@Test
	void terminate() {
		admin.approve();
		admin.terminate();

		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.TERMINATED);
	}

	@Test
	void terminateFailed() {
		assertThatThrownBy(() -> admin.terminate()).isInstanceOf(
			IllegalStateException.class);
	}

	@Test
	void updateInfo() {
		admin.approve();

		admin.updateInfo(adminInfoUpdateRequest());

		assertThat(admin.getFirstName()).isEqualTo("Taeyun2");
	}

	@Test
	void updateInfoFailed() {
		assertThatThrownBy(() -> admin.updateInfo(adminInfoUpdateRequest())).isInstanceOf(IllegalStateException.class);

		admin.approve();
		admin.updateInfo(adminInfoUpdateRequest());

		assertThat(admin.getFirstName()).isEqualTo("Taeyun2");
	}

	@Test
	void createAccount() {
		admin.setAccount(admin.getAccounts().getFirst());
		assertThat(admin.getAccount().getLoginId()).isEqualTo(admin.getEmail().email());
		assertThat(admin.getAccounts().size()).isEqualTo(1);
	}

	@Test
	void addCountFail() {
		assertThat(admin.getAccounts().size()).isEqualTo(1);
		assertThatThrownBy(() -> admin.addAccount(AccountProvider.KAKAO, "kakaouserid")).isInstanceOf(
			IllegalStateException.class);
	}

	@Test
	void addCount() {
		assertThat(admin.getAccounts().size()).isEqualTo(1);

		admin.approve();
		admin.addAccount(AccountProvider.KAKAO, "kakaouserid");

		assertThat(admin.getStatusCode()).isEqualTo(AdminStatus.APPROVED);
		assertThat(admin.getAccounts().size()).isEqualTo(2);
		assertThat(admin.getAccounts().getLast().getLoginId()).isEqualTo("kakaouserid");
	}

	@Test
	void changePasswordFails() {
		Account account = admin.getAccounts().getFirst();
		admin.setAccount(account);

		assertThatThrownBy(() -> admin.changePassword("test123452", "test12345", passwordEncoder)).isInstanceOf(
			IllegalStateException.class).hasMessage("Passwords do not match.");
	}

	@Test
	void changePasswordStateFails() {
		admin.approve();
		admin.addAccount(AccountProvider.KAKAO, "kakaouserid");

		Account account = admin.getAccounts().getLast();
		admin.setAccount(account);

		assertThatThrownBy(() -> admin.changePassword("test123452", "test12345", passwordEncoder)).isInstanceOf(
			IllegalStateException.class).hasMessage("Current account is not an email account.");
	}

	@Test
	void changePassword() {
		Account account = admin.getAccounts().getFirst();
		admin.setAccount(account);

		admin.changePassword("test12345", "test123452", passwordEncoder);

		assertThat(passwordEncoder.matches("test123452", admin.getAccount().getPasswordHash())).isTrue();
	}

	@Test
	void delete() {
		admin.delete();

		assertThat(admin.getDeleted()).isEqualTo(1);
	}

	@Test
	void loginByEmailFails() {
		admin.approve();
		admin.addAccount(AccountProvider.KAKAO, "kakaouserid");

		assertThatThrownBy(() -> admin.authenticateAccountByEmail("test123452", passwordEncoder)).isInstanceOf(
			IllegalStateException.class).hasMessage("Login id or password is incorrect.");
	}

	@Test
	void loginByEmail() {
		admin.approve();
		admin.addAccount(AccountProvider.KAKAO, "kakaouserid");

		admin.authenticateAccountByEmail("test12345", passwordEncoder);
	}
}
