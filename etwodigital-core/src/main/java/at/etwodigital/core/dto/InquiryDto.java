package at.etwodigital.core.dto;

import at.etwodigital.core.dto.Options.*;
import at.etwodigital.core.entity.MailStatus;
import java.math.BigDecimal;
import java.time.*;
import jakarta.validation.constraints.*;

public record InquiryDto(Long id, Instant createdAt,
    @NotBlank @Size(max=255) String contact,
    @Size(max=255) String company,
    @NotBlank @Email @Size(max=255) String email,
    @Size(max=255) String phone,
    @Size(max=255) String interests,
    @Size(max=255) String budget,
    @NotBlank @Size(max=4000) String notes,
    @NotNull Stage status,
    Long customerId,
    MailStatus officeMailStatus,
    MailStatus confirmationMailStatus) {}
