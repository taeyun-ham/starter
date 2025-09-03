package andalos.starter.domain;

import java.time.Instant;
import java.util.Objects;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.proxy.HibernateProxy;

import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.ToString;

@MappedSuperclass
@Getter
@ToString
public abstract class AbstractEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Getter(onMethod_ = {@Nullable})
	@Column(name = "ID")
	// package-info.java 에 NonNullApi 를 적용했기 때문에 @Nullable 을 명시해야 한다. 영속화 시키기 전에는 id 가 null 일 수 있다.
	private Long id;

	@Column(name = "DELETED")
	protected Integer deleted;

	@Column(name = "CREATED_BY")
	protected Long createdBy;

	@CreationTimestamp
	@Column(name = "CREATED_AT", updatable = false)
	protected Instant createdAt;

	@Column(name = "LAST_MODIFIED_BY")
	protected Long lastModifiedBy;

	@UpdateTimestamp
	@Column(name = "LAST_MODIFIED_AT")
	protected Instant lastModifiedAt;

	@Override
	public final boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null) {
			return false;
		}
		Class<?> oEffectiveClass =
			o instanceof HibernateProxy ? ((HibernateProxy)o).getHibernateLazyInitializer().getPersistentClass() :
				o.getClass();
		Class<?> thisEffectiveClass =
			this instanceof HibernateProxy ? ((HibernateProxy)this).getHibernateLazyInitializer().getPersistentClass() :
				this.getClass();
		if (thisEffectiveClass != oEffectiveClass) {
			return false;
		}
		AbstractEntity that = (AbstractEntity)o;
		return getId() != null && Objects.equals(getId(), that.getId());
	}

	@Override
	public final int hashCode() {
		return this instanceof HibernateProxy ?
			((HibernateProxy)this).getHibernateLazyInitializer().getPersistentClass().hashCode() :
			getClass().hashCode();
	}
}
