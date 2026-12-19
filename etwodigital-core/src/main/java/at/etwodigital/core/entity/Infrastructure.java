package at.etwodigital.core.entity;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.persistence.*;

@Entity
@Table(name="infrastructure")
public class Infrastructure extends BaseEntity {
    public String title;
    public BigDecimal amount;
    @Enumerated(EnumType.STRING)
    public Cycle cycle;
    public LocalDate startDate;
    public LocalDate endDate;
    @Enumerated(EnumType.STRING)
    public Mode mode;
}
