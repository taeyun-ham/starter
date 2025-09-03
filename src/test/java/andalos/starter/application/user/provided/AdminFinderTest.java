package andalos.starter.application.user.provided;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminFixture;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@SpringBootTest
@Transactional
class AdminFinderTest {
	@Autowired
	private AdminRegister adminRegister;

	@Autowired
	private AdminFinder adminFinder;

	@Autowired
	private EntityManager entityManager;

	@Test
	void find() {
		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());
		entityManager.flush();
		entityManager.clear();

		Admin found = adminFinder.find(admin.getId());

		assertThat(found.getId()).isEqualTo(admin.getId());
		assertThat(found.getAccounts().size()).isEqualTo(1);
	}

	@Test
	void findFails() {
		assertThatThrownBy(() -> adminFinder.find(99L)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void findByEmail() {
		Admin admin = adminRegister.register(AdminFixture.createAdminRegisterRequest());

		entityManager.flush();
		entityManager.clear();

		Admin found = adminFinder.findByEmail(admin.getEmail().email());

		assertThat(found.getId()).isEqualTo(admin.getId());
	}
}
