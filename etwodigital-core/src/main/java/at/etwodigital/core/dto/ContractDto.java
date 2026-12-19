package at.etwodigital.core.dto;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.validation.constraints.*;

public record ContractDto(Long id, Instant createdAt,
    @NotNull Long customerId,
    @NotBlank @Size(max=255) String title,
    @NotBlank @Size(max=255) String category,
    @NotNull @Positive @Digits(integer=12,fraction=2) BigDecimal amount,
    @NotNull Cycle cycle,
    @NotNull LocalDate startDate,
    LocalDate endDate,
    @Size(max=255) String notice,
    Boolean renewal) {}
