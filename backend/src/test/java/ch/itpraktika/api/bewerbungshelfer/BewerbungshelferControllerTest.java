package ch.itpraktika.api.bewerbungshelfer;

import ch.itpraktika.api.config.SecurityConfig;
import ch.itpraktika.api.user.AuthenticationRateLimitService;
import ch.itpraktika.api.user.RevokedTokenRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BewerbungshelferController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class BewerbungshelferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GeminiFeedbackService feedbackService;

    @MockitoBean
    private AuthenticationRateLimitService rateLimitService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private RevokedTokenRepository revokedTokenRepository;

    @Test
    void shouldRequireAuthentication() throws Exception {
        mockMvc.perform(post("/api/v1/bewerbungshelfer/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"motivationsschreiben":"Mein Text","lebenslauf":""}
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(feedbackService);
    }

    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void shouldReturnFeedbackForAnAuthenticatedStudent() throws Exception {
        when(feedbackService.createFeedback(any(FeedbackRequest.class)))
                .thenReturn("Gute Grundlage. Ergänze ein konkretes Projekt.");

        mockMvc.perform(post("/api/v1/bewerbungshelfer/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "motivationsschreiben": "Ich interessiere mich für Informatik.",
                                  "lebenslauf": "Schulprojekt: kleine Website"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feedback")
                        .value("Gute Grundlage. Ergänze ein konkretes Projekt."));

        verify(rateLimitService).check(
                "bewerbungs-feedback",
                "127.0.0.1",
                "student@example.com",
                5,
                java.time.Duration.ofMinutes(15)
        );
    }

    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void shouldRejectWhenBothDocumentsAreEmpty() throws Exception {
        mockMvc.perform(post("/api/v1/bewerbungshelfer/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"motivationsschreiben":"  ","lebenslauf":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.message")
                        .value("Füge mindestens einen Text für das Feedback ein."));

        verifyNoInteractions(feedbackService);
    }

    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void shouldRejectDocumentsAboveTheTextLimit() throws Exception {
        String tooLongText = "a".repeat(12001);
        String request = """
                {"motivationsschreiben":"%s","lebenslauf":""}
                """.formatted(tooLongText);

        mockMvc.perform(post("/api/v1/bewerbungshelfer/feedback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));

        verifyNoInteractions(feedbackService);
    }
}
