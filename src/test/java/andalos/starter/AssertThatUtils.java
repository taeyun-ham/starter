package andalos.starter;

import static org.assertj.core.api.Assertions.*;

import java.util.function.Consumer;

import org.assertj.core.api.AssertProvider;
import org.springframework.test.json.JsonPathValueAssert;

import andalos.starter.domain.user.AdminRegisterRequest;

public class AssertThatUtils {
	public static Consumer<AssertProvider<JsonPathValueAssert>> notNull() {
		return value -> assertThat(value).isNotNull();
	}

	public static Consumer<AssertProvider<JsonPathValueAssert>> equalsTo(
		AdminRegisterRequest request) {
		return value -> assertThat(value).isEqualTo(request.firstName());
	}
}
