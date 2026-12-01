package ch.itpraktika.api.bewerbungshelfer;

import ch.itpraktika.api.user.AuthenticationRateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/bewerbungshelfer")
public class BewerbungshelferController {

    private final GeminiFeedbackService feedbackService;
    private final AuthenticationRateLimitService rateLimitService;

    public BewerbungshelferController(
            GeminiFeedbackService feedbackService,
            AuthenticationRateLimitService rateLimitService
    ) {
        this.feedbackService = feedbackService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/feedback")
    public FeedbackResponse feedback(
            @Valid @RequestBody FeedbackRequest request,
            Authentication authentication,
            HttpServletRequest httpRequest
    ) {
        if (!request.hasText()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Füge mindestens einen Text für das Feedback ein."
            );
        }

        rateLimitService.check(
                "bewerbungs-feedback",
                httpRequest.getRemoteAddr(),
                authentication.getName(),
                5,
                Duration.ofMinutes(15)
        );
        return new FeedbackResponse(feedbackService.createFeedback(request));
    }
}
