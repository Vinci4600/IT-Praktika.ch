package ch.itpraktika.api.contact;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

@Service
public class CompanyInquiryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CompanyInquiryService.class);

    private final JavaMailSender mailSender;
    private final String recipient;
    private final String fromAddress;

    public CompanyInquiryService(
            JavaMailSender mailSender,
            @Value("${app.contact.recipient:}") String recipient,
            @Value("${app.mail.from}") String fromAddress
    ) {
        this.mailSender = mailSender;
        this.recipient = recipient;
        this.fromAddress = fromAddress;
    }

    public void send(CompanyInquiryRequest request) {
        if (recipient.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Der E-Mail-Empfang ist noch nicht konfiguriert."
            );
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, StandardCharsets.UTF_8.name());
            String company = singleLine(request.firma());
            helper.setFrom(fromAddress);
            helper.setTo(recipient);
            helper.setReplyTo(request.email().strip());
            helper.setSubject("Firmenanfrage: " + company);
            helper.setText("""
                    Neue Firmenanfrage über IT-Praktika

                    Firma: %s
                    Kontaktperson: %s
                    E-Mail: %s
                    Telefon: %s
                    Anliegen: %s
                    Bevorzugte Rückrufzeit: %s

                    Nachricht:
                    %s
                    """.formatted(
                    company,
                    singleLine(request.kontaktperson()),
                    request.email().strip(),
                    singleLine(request.telefon()),
                    singleLine(request.anliegen()),
                    singleLine(request.rueckrufzeit()),
                    request.nachricht() == null || request.nachricht().isBlank()
                            ? "Keine zusätzliche Nachricht"
                            : request.nachricht().strip()
            ));
            mailSender.send(message);
        } catch (MailException | MessagingException exception) {
            LOGGER.error(
                    "Firmenanfrage konnte nicht per E-Mail zugestellt werden ({}).",
                    exception.getClass().getSimpleName()
            );
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Die Anfrage konnte gerade nicht per E-Mail versendet werden. Bitte versuche es später erneut."
            );
        }
    }

    private static String singleLine(String value) {
        return value.replaceAll("[\\p{Cntrl}]+", " ").strip();
    }
}
