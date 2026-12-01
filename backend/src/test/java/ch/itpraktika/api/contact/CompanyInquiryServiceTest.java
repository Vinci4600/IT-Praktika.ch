package ch.itpraktika.api.contact;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.server.ResponseStatusException;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CompanyInquiryServiceTest {

    @Test
    void shouldSendInquiryToConfiguredRecipientAndSetReplyTo() throws Exception {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        CompanyInquiryService service = new CompanyInquiryService(
                mailSender,
                "owner@example.org",
                "no-reply@example.org"
        );

        service.send(new CompanyInquiryRequest(
                "Beispiel AG",
                "Alex Beispiel",
                "kontakt@example.org",
                "+41 44 123 45 67",
                "Praktikumsstelle ausschreiben",
                "Vormittags",
                "Wir möchten eine Stelle melden.",
                true
        ));

        verify(mailSender).send(message);
        assertThat(message.getRecipients(Message.RecipientType.TO)[0].toString())
                .isEqualTo("owner@example.org");
        assertThat(message.getReplyTo()[0].toString()).isEqualTo("kontakt@example.org");
        assertThat(message.getSubject()).isEqualTo("Firmenanfrage: Beispiel AG");
        assertThat(message.getContent().toString()).contains("Wir möchten eine Stelle melden.");
    }

    @Test
    void shouldNotSendWhenRecipientIsNotConfigured() {
        JavaMailSender mailSender = mock(JavaMailSender.class);
        CompanyInquiryService service = new CompanyInquiryService(
                mailSender,
                "",
                "no-reply@example.org"
        );

        assertThatThrownBy(() -> service.send(new CompanyInquiryRequest(
                "Beispiel AG",
                "Alex Beispiel",
                "kontakt@example.org",
                "+41 44 123 45 67",
                "Praktikumsstelle ausschreiben",
                "Vormittags",
                "",
                true
        ))).isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(mailSender);
    }
}
