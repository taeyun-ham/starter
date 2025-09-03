package andalos.starter.domain.user;

import static java.util.Objects.*;

import andalos.starter.domain.shared.Email;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "TB_MEMBER", uniqueConstraints = {
	@UniqueConstraint(name = "UK_EMAIL", columnNames = "EMAIL")
})
@DiscriminatorValue("TB_MEMBER")
@Getter
@ToString(callSuper = true)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends User {
	@Embedded
	protected Email email;

	@Enumerated(EnumType.STRING)
	@Column(length = 100, nullable = false)
	private MemberStatus statusCode;

	// 정적 팩토리 메서드
	public static Member register(MemberRegisterRequest createRequest, PasswordEncoder passwordEncoder) {
		Member member = new Member();

		member.email = new Email(createRequest.email());
		member.firstName = requireNonNull(createRequest.name());
		member.lastName = requireNonNull(createRequest.name());
		// member.password = requireNonNull(passwordEncoder.encode(createRequest.password()));
		member.statusCode = MemberStatus.PENDING;

		// member.detail = MemberDetail.create();

		return member;
	}
}
