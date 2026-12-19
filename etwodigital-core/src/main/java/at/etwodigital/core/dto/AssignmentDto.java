package at.etwodigital.core.dto;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.validation.constraints.*;

public record AssignmentDto(Long id, Instant createdAt,
    @NotNull Long infrastructureId,
    @NotNull Long customerId,
    @NotNull LocalDate startDate,
    LocalDate endDate,
    @Positive @DecimalMax("100") @Digits(integer=3,fraction=2) BigDecimal percent) {}
