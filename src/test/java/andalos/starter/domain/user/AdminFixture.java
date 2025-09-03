package andalos.starter.domain.user;

public class AdminFixture {
	public static AdminRegisterRequest createAdminRegisterRequest() {
		return new AdminRegisterRequest("Taeyun", "Ham", "taeyun8.ham@gmail.com", "test12345", "KR", "010-3523-3696");
	}

	public static AdminRegisterRequest createAdminRegisterRequest2() {
		return new AdminRegisterRequest("Taeyun2", "Ham", "taeyun82.ham@gmail.com", "test12345", "KR", "010-3523-3696");
	}

	public static AdminRegisterRequest createAdminRegisterRequestForValidation() {
		return new AdminRegisterRequest("Taeyun", "Ham", "taeyun8.hamgmail.com", "test12345", "KR", "010-3523-3696");
	}

	public static AdminInfoUpdateRequest adminInfoUpdateRequest() {
		return new AdminInfoUpdateRequest("Taeyun2", "Ham", "KR", "010-3523-3696");
	}

	public static PasswordEncoder createPasswordEncoder() {
		return new PasswordEncoder() {
			@Override
			public String encode(String password) {
				return password.toUpperCase();
			}

			@Override
			public boolean matches(String password, String passwordHash) {
				return encode(password).equals(passwordHash);
			}
		};
	}

	public static Admin createAdmin(Long id) {
		return Admin.register(AdminFixture.createAdminRegisterRequest(), createPasswordEncoder());
	}
}
