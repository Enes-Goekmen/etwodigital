package at.etwodigital.core.dto;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.validation.constraints.*;

public record InfrastructureDto(Long id, Instant createdAt,
    @NotBlank @Size(max=255) String title,
    @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,
    @NotNull Cycle cycle,
    @NotNull LocalDate startDate,
    LocalDate endDate,
    @NotNull Mode mode) {}
