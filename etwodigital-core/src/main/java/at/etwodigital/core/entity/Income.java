package at.etwodigital.core.entity;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.persistence.*;

@Entity
@Table(name="income")
public class Income extends BaseEntity {
    public Long customerId;
    public String title;
    public BigDecimal amount;
    public LocalDate startDate;
}
