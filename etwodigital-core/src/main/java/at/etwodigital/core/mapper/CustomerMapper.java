package at.etwodigital.core.mapper;

import at.etwodigital.core.entity.Customer;
import at.etwodigital.core.dto.CustomerDto;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper implements BaseMapper<Customer, CustomerDto> {
    public CustomerDto toDto(Customer row) {
        return new CustomerDto(row.id, row.createdAt, row.company, row.contact, row.email, row.phone, row.address, row.vat, row.website, row.notes, row.status);
    }

    public Customer toEntity(CustomerDto dto) {
        var row = new Customer();
        row.company = dto.company();
        row.contact = dto.contact();
        row.email = dto.email();
        row.phone = dto.phone();
        row.address = dto.address();
        row.vat = dto.vat();
        row.website = dto.website();
        row.notes = dto.notes();
        row.status = dto.status();
        return row;
    }
}
