package at.etwodigital.core.dto;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.validation.constraints.*;

public record CustomerDto(Long id, Instant createdAt,
    @NotBlank @Size(max=255) String company,
    @Size(max=255) String contact,
    @Email @Size(max=255) String email,
    @Size(max=255) String phone,
    @Size(max=255) String address,
    @Size(max=255) String vat,
    @Size(max=255) String website,
    @Size(max=4000) String notes,
    @NotNull CustomerStatus status) {}
