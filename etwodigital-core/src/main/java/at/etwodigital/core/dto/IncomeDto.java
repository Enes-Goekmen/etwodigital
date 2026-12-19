package at.etwodigital.core.dto;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.validation.constraints.*;

public record IncomeDto(Long id, Instant createdAt,
    @NotNull Long customerId,
    @NotBlank @Size(max=255) String title,
    @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,
    @NotNull LocalDate startDate) {}
