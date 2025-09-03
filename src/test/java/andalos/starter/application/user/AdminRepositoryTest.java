package andalos.starter.application.user;

import static andalos.starter.domain.user.AdminFixture.*;
import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import andalos.starter.application.user.required.AdminRepository;
import andalos.starter.domain.shared.Email;
import andalos.starter.domain.user.Admin;
import andalos.starter.domain.user.AdminStatus;
import jakarta.persistence.EntityManager;

@DataJpaTest // 스프링 부트 프레임워크에서 제공해주는 메모리기반 DB 를 사용하게 해준다.
class AdminRepositoryTest {
	@Autowired
	AdminRepository adminRepository;

	@Autowired
	EntityManager entityManager;

	@Test
	void createAdmin() {
		Admin admin = Admin.register(createAdminRegisterRequest(), createPasswordEncoder());
		assertThat(admin.getId()).isNull();
		adminRepository.save(admin);
		entityManager.flush();
		entityManager.clear();
		var found = adminRepository.findById(admin.getId()).orElseThrow();
		assertThat(found.getStatusCode()).isEqualTo(AdminStatus.PENDING);
	}

	@Test
	void findByEmail() {
		Admin admin = Admin.register(createAdminRegisterRequest(), createPasswordEncoder());
		assertThat(admin.getId()).isNull();
		adminRepository.save(admin);
		entityManager.flush();
		entityManager.clear();

		var found = adminRepository.findByEmail(new Email("taeyun8.ham@gmail.com")).orElseThrow();
		assertThat(found.getStatusCode()).isEqualTo(AdminStatus.PENDING);
	}

	@Test
	void duplicateEmailFail() {
		Admin admin = Admin.register(createAdminRegisterRequest(), createPasswordEncoder());
		assertThat(admin.getId()).isNull();
		adminRepository.save(admin);

		Admin admin2 = Admin.register(createAdminRegisterRequest(), createPasswordEncoder());
		assertThatThrownBy(() -> adminRepository.save(admin2)).isInstanceOf(DataIntegrityViolationException.class);
	}
}
