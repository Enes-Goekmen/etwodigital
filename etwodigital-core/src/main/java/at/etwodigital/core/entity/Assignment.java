package at.etwodigital.core.entity;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.persistence.*;

@Entity
@Table(name="assignment")
public class Assignment extends BaseEntity {
    public Long infrastructureId;
    public Long customerId;
    public LocalDate startDate;
    public LocalDate endDate;
    public BigDecimal percent;
}
