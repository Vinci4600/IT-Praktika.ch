package ch.itpraktika.api.contact;

import ch.itpraktika.api.user.AuthenticationRateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/contact")
public class CompanyInquiryController {

    private final CompanyInquiryService inquiryService;
    private final AuthenticationRateLimitService rateLimitService;

    public CompanyInquiryController(
            CompanyInquiryService inquiryService,
            AuthenticationRateLimitService rateLimitService
    ) {
        this.inquiryService = inquiryService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/firmen")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void submitCompanyInquiry(
            @Valid @RequestBody CompanyInquiryRequest request,
            HttpServletRequest httpRequest
    ) {
        if (!request.datenschutzBestaetigt()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bitte bestätige die Hinweise zur Verarbeitung deiner Angaben."
            );
        }

        rateLimitService.check(
                "company-inquiry",
                httpRequest.getRemoteAddr(),
                "",
                5,
                Duration.ofHours(1)
        );
        inquiryService.send(request);
    }
}
