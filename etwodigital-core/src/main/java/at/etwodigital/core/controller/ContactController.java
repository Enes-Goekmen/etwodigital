package at.etwodigital.core.controller;

import at.etwodigital.core.dto.*;
import at.etwodigital.core.dto.Options.*;
import at.etwodigital.core.entity.*;
import at.etwodigital.core.repository.*;
import at.etwodigital.core.service.ContactRateLimiter;
import at.etwodigital.core.service.EmailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ContactController {
    private final InquiryRepository inquiries;
    private final CustomerRepository customers;
    private final ContactRateLimiter limiter;
    public ContactController(InquiryRepository inquiries, CustomerRepository customers, ContactRateLimiter limiter) {
        this.inquiries = inquiries;
        this.customers = customers;
        this.limiter = limiter;
    }

    @GetMapping("/token")
    public Map<String,String> token(CsrfToken csrf, Principal user) {
        return Map.of("token",csrf.getToken(),"user",user == null ? "" : user.getName());
    }

    public record Contact(@NotBlank @Size(max=255) String contact, @Size(max=255) String company,
        @NotBlank @Email @Size(max=255) String email, @Size(max=255) String phone,
        @Size(max=255) String interests, @Size(max=255) String budget,
        @NotBlank @Size(max=4000) String notes, @AssertTrue boolean consent,
        @Size(max=255) String websiteUrl) {}

    @PostMapping("/contact")
    public Map<String,Long> receive(@Valid @RequestBody Contact data, HttpServletRequest request) {
        if (data.websiteUrl() != null && !data.websiteUrl().isBlank()) throw new IllegalArgumentException("Anfrage konnte nicht verarbeitet werden.");
        String email = EmailService.validateAddress(data.email());
        limiter.accept(email, request.getRemoteAddr());
        var row = new Inquiry();
        row.contact = data.contact();
        row.company = data.company();
        row.email = email;
        row.submissionEmail = email;
        row.officeMailStatus = MailStatus.PENDING;
        row.confirmationMailStatus = MailStatus.PENDING;
        row.phone = data.phone();
        row.interests = data.interests();
        row.budget = data.budget();
        row.notes = data.notes();
        row.status = Stage.Neu;
        return Map.of("id", inquiries.save(row).id);
    }

    @PostMapping("/inquiry/{id}/convert") @Transactional
    public Long convert(@PathVariable Long id) {
        var row = inquiries.findLockedById(id).orElseThrow(IllegalArgumentException::new);
        if (row.customerId != null) return row.customerId;
        var customer = new Customer();
        customer.company = row.company == null || row.company.isBlank() ? row.contact : row.company;
        customer.contact = row.contact;
        customer.email = row.email;
        customer.phone = row.phone;
        customer.notes = row.notes;
        customer.status = CustomerStatus.Aktiv;
        row.customerId = customers.save(customer).id;
        row.status = Stage.Gewonnen;
        return row.customerId;
    }
}
