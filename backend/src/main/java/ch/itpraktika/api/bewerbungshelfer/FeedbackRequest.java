package ch.itpraktika.api.bewerbungshelfer;

import jakarta.validation.constraints.Size;

public record FeedbackRequest(
        @Size(max = 12000) String motivationsschreiben,
        @Size(max = 12000) String lebenslauf
) {
    public boolean hasText() {
        return hasContent(motivationsschreiben) || hasContent(lebenslauf);
    }

    private static boolean hasContent(String value) {
        return value != null && !value.isBlank();
    }
}
