package at.etwodigital.core.entity;

import at.etwodigital.core.dto.Options.*;
import java.math.BigDecimal;
import java.time.*;
import jakarta.persistence.*;

@Entity
@Table(name="customer")
public class Customer extends BaseEntity {
    public String company;
    public String contact;
    public String email;
    public String phone;
    public String address;
    public String vat;
    public String website;
    public String notes;
    @Enumerated(EnumType.STRING)
    public CustomerStatus status;
}
