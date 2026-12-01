package ch.itpraktika.api.contact;

import ch.itpraktika.api.config.SecurityConfig;
import ch.itpraktika.api.user.AuthenticationRateLimitService;
import ch.itpraktika.api.user.RevokedTokenRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CompanyInquiryController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class CompanyInquiryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CompanyInquiryService inquiryService;

    @MockitoBean
    private AuthenticationRateLimitService rateLimitService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private RevokedTokenRepository revokedTokenRepository;

    @Test
    void shouldAcceptPublicCompanyInquiryAndApplyRateLimit() throws Exception {
        mockMvc.perform(post("/api/v1/contact/firmen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isAccepted());

        verify(rateLimitService).check(
                "company-inquiry",
                "127.0.0.1",
                "",
                5,
                java.time.Duration.ofHours(1)
        );
        verify(inquiryService).send(any(CompanyInquiryRequest.class));
    }

    @Test
    void shouldRequirePrivacyConfirmation() throws Exception {
        mockMvc.perform(post("/api/v1/contact/firmen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest().replace(
                                "\"datenschutzBestaetigt\": true",
                                "\"datenschutzBestaetigt\": false"
                        )))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inquiryService, rateLimitService);
    }

    @Test
    void shouldRejectInvalidEmailAddress() throws Exception {
        mockMvc.perform(post("/api/v1/contact/firmen")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest().replace(
                                "kontakt@example.org",
                                "not-an-email"
                        )))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(inquiryService, rateLimitService);
    }

    private static String validRequest() {
        return """
                {
                  "firma": "Beispiel AG",
                  "kontaktperson": "Alex Beispiel",
                  "email": "kontakt@example.org",
                  "telefon": "+41 44 123 45 67",
                  "anliegen": "Praktikumsstelle ausschreiben",
                  "rueckrufzeit": "Vormittags",
                  "nachricht": "Wir möchten eine Stelle melden.",
                  "datenschutzBestaetigt": true
                }
                """;
    }
}
