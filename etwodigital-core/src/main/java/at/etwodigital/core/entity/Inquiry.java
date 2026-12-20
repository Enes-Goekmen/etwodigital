package at.etwodigital.core.entity;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.persistence.*;

@Entity
@Table(name="inquiry")
public class Inquiry extends BaseEntity {
    public String contact;
    public String company;
    public String email;
    public String phone;
    public String interests;
    public String budget;
    public String notes;
    @Enumerated(EnumType.STRING)
    public Stage status;
    public Long customerId;
    @Column(updatable=false)
    public String submissionEmail;
    @Enumerated(EnumType.STRING) @Column(updatable=false, length=30)
    public MailStatus officeMailStatus;
    @Enumerated(EnumType.STRING) @Column(updatable=false, length=30)
    public MailStatus confirmationMailStatus;
}
