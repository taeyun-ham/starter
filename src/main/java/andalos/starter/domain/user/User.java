package andalos.starter.domain.user;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import andalos.starter.domain.AbstractEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "TB_USER")
@Inheritance(strategy = InheritanceType.JOINED) // 상속 구현 전략 선택
@DiscriminatorColumn(name = "USER_TYPE_CODE")
@Getter
@ToString(callSuper = true, exclude = "accounts") // detail 은 toString 에 포함하지 말것.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends AbstractEntity {

	@Column(name = "FIRST_NAME", length = 200, nullable = false)
	protected String firstName;

	@Column(name = "LAST_NAME", length = 200, nullable = false)
	protected String lastName;

	@Column(name = "COUNTRY_CODE", length = 100, nullable = false)
	protected String countryCode;

	@Column(name = "TEL_NUMBER", length = 100, nullable = false)
	protected String telNumber;

	@Column(name = "REG_AT")
	protected Instant regAt;

	@Column(name = "LEAVE_AT")
	protected Instant leaveAt;

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
	protected List<Account> accounts = new ArrayList<>();
}
