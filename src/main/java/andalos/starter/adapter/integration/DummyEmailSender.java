package andalos.starter.adapter.integration;

import org.springframework.context.annotation.Fallback;
import org.springframework.stereotype.Component;

import andalos.starter.application.user.required.EmailSender;
import andalos.starter.domain.shared.Email;

@Component
@Fallback
public class DummyEmailSender implements EmailSender {
	@Override
	public void send(Email email, String subject, String body) {
		System.out.println("DummyEmailSender.send email: " + email);
	}
}
