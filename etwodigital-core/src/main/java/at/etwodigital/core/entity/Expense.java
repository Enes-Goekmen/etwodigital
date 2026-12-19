package at.etwodigital.core.entity;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.persistence.*;

@Entity
@Table(name="expense")
public class Expense extends BaseEntity {
    public Long customerId;
    public String title;
    public String category;
    public BigDecimal amount;
    @Enumerated(EnumType.STRING)
    public Cycle cycle;
    public LocalDate startDate;
    public LocalDate endDate;
}
