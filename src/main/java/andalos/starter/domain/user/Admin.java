package andalos.starter.domain.user;

import static java.util.Objects.*;
import static org.springframework.util.Assert.*;

import java.time.Instant;

import org.springframework.security.access.AccessDeniedException;

import andalos.starter.domain.shared.Email;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Entity
@Table(name = "TB_ADMIN", uniqueConstraints = {
	@UniqueConstraint(name = "UK_EMAIL", columnNames = "EMAIL"),
	@UniqueConstraint(name = "UK_ACCOUNT_ID", columnNames = "ACCOUNT_ID")
})
@DiscriminatorValue("TB_ADMIN")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Admin extends User {
	@Embedded
	protected Email email;

	@Column(name = "STATUS_CODE")
	@Enumerated(EnumType.STRING)
	protected AdminStatus statusCode;

	@Column(name = "APPROVED_AT")
	protected Instant approvedAt;

	@Setter
	@OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JoinColumn(name = "ACCOUNT_ID")
	protected Account account;

	public static Admin register(AdminRegisterRequest request, PasswordEncoder passwordEncoder) {
		Admin admin = new Admin();

		admin.firstName = requireNonNull(request.firstName());
		admin.lastName = request.lastName();
		admin.email = new Email(request.email());
		admin.countryCode = requireNonNull(request.countryCode());
		admin.telNumber = requireNonNull(request.telNumber());
		admin.statusCode = AdminStatus.PENDING;
		admin.regAt = Instant.now();
		admin.deleted = 0;
		admin.accounts.add(Account.create(admin, passwordEncoder, request.password()));

		return admin;
	}

	public void approve() {
		checkPendingStatus();
		this.statusCode = AdminStatus.APPROVED;
		this.approvedAt = Instant.now();
		// this.lastModifiedBy = requireNonNull(SecurityContextHolder.getContext().getAuthentication().getPrincipal());
	}

	public void suspend() {
		checkPendingStatus();
		this.statusCode = AdminStatus.SUSPENDED;
	}

	public void terminate() {
		checkApprovedStatus();
		this.statusCode = AdminStatus.TERMINATED;
		this.leaveAt = Instant.now();
	}

	public void updateInfo(AdminInfoUpdateRequest request) {
		checkApprovedStatus();
		this.firstName = requireNonNull(request.firstName());
		this.lastName = request.lastName();
		this.telNumber = requireNonNull(request.telNumber());
		this.countryCode = requireNonNull(request.countryCode());
	}

	public void delete() {
		this.deleted = 1;
		// this.lastModifiedBy = requireNonNull(SecurityContextHolder.getContext().getAuthentication().getPrincipal());
	}

	public void addAccount(AccountProvider provider, String loginId) {
		checkApprovedStatus();
		this.accounts.add(Account.add(this, provider, loginId));
	}

	public void authenticateAccountByEmail(String password, PasswordEncoder passwordEncoder) {
		try {
			checkApprovedStatus();
		} catch (IllegalStateException e) {
			throw new AccessDeniedException(e.getMessage());
		}

		Account emailAccount = this.accounts.stream()
			.filter(account -> account.getProvider() == AccountProvider.EMAIL && this.email.email()
				.equals(account.getLoginId()))
			.findFirst()
			.orElseThrow(() -> new EntityNotFoundException("No account found for email: " + this.email));

		state(emailAccount.verifyPassword(password, passwordEncoder), "Login id or password is incorrect.");
	}

	public void changePassword(String oldPassword, String newPassword, PasswordEncoder passwordEncoder) {
		state(account.getProvider() == AccountProvider.EMAIL, "Current account is not an email account.");
		state(account.verifyPassword(oldPassword, passwordEncoder), "Passwords do not match.");

		account.changePassword(newPassword, passwordEncoder);
	}

	private void checkApprovedStatus() {
		state(this.statusCode == AdminStatus.APPROVED, "The status is not approved.");
	}

	private void checkPendingStatus() {
		state(this.statusCode == AdminStatus.PENDING, "The status is not pending.");
	}

	@Override
	@NonNull
	public String toString() {
		return getClass().getSimpleName()
			+ "(" + "id = " + getId() + ", "
			+ "statusCode = " + getStatusCode() + ", "
			+ "firstName = " + getFirstName() + ", "
			+ "lastName = " + getLastName() + ", "
			+ "email = " + getEmail() + ", "
			+ "countryCode = " + getCountryCode() + ", "
			+ "telNumber = " + getTelNumber() + ", "
			+ "regAt = " + getRegAt() + ", "
			+ "leaveAt = " + getLeaveAt() + ", "
			+ "deleted = " + getDeleted() + ", "
			+ "createdBy = " + getCreatedBy() + ", "
			+ "createdAt = " + getCreatedAt() + ", "
			+ "lastModifiedBy = " + getLastModifiedBy() + ", "
			+ "lastModifiedAt = " + getLastModifiedAt() + ")";
	}
}
