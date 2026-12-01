package ch.itpraktika.api.bewerbungshelfer;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.containsString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GeminiFeedbackServiceTest {

    private static final String API_KEY = "test-api-key";
    private static final String MODEL = "gemini-3.5-flash-lite";

    @Test
    void shouldSendDocumentsToGeminiAndReturnGeneratedText() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GeminiFeedbackService service = new GeminiFeedbackService(builder.build(), API_KEY, MODEL);

        server.expect(requestTo(
                        "https://generativelanguage.googleapis.com/v1beta/models/"
                                + MODEL + ":generateContent"
                ))
                .andExpect(header("x-goog-api-key", API_KEY))
                .andExpect(content().string(containsString("MOTIVATIONSSCHREIBEN")))
                .andExpect(content().string(containsString("Schulprojekt Website")))
                .andRespond(withSuccess("""
                        {
                          "candidates": [{
                            "content": {
                              "parts": [
                                {"text": "Gute Grundlage."},
                                {"text": " Nenne ein konkretes Projekt."}
                              ]
                            }
                          }]
                        }
                        """, MediaType.APPLICATION_JSON));

        String feedback = service.createFeedback(new FeedbackRequest(
                "Ich suche ein Praktikum.",
                "Schulprojekt Website"
        ));

        assertThat(feedback).isEqualTo("Gute Grundlage.\n Nenne ein konkretes Projekt.");
        server.verify();
    }

    @Test
    void shouldExplainWhenApiKeyIsNotConfigured() {
        GeminiFeedbackService service = new GeminiFeedbackService(
                RestClient.builder()
                        .baseUrl("https://generativelanguage.googleapis.com")
                        .build(),
                "",
                MODEL
        );

        assertThatThrownBy(() -> service.createFeedback(new FeedbackRequest("Text", null)))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        exception -> assertThat(exception.getStatusCode())
                                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
                );
    }
}
