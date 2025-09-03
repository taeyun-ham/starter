package andalos.starter;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import andalos.starter.application.user.required.EmailSender;

@TestConfiguration
public class StarterTestConfiguration {
	@Bean
	public EmailSender emailSender() {
		return (email, subject, body) -> System.out.println("Sending email: " + email);
	}

	// @Bean
	// public PasswordEncoder passwordEncoder() {
	// 	return MemberFixture.createPasswordEncoder();
	// }
}
