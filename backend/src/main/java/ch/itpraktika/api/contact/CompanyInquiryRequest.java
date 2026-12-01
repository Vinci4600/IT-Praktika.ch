package ch.itpraktika.api.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyInquiryRequest(
        @NotBlank @Size(max = 160) String firma,
        @NotBlank @Size(max = 160) String kontaktperson,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 40) String telefon,
        @NotBlank @Size(max = 100) String anliegen,
        @NotBlank @Size(max = 100) String rueckrufzeit,
        @Size(max = 3000) String nachricht,
        boolean datenschutzBestaetigt
) {
}
