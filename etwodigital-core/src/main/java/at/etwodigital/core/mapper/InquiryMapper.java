package at.etwodigital.core.mapper;

import at.etwodigital.core.entity.Inquiry;
import at.etwodigital.core.dto.InquiryDto;
import org.springframework.stereotype.Component;

@Component
public class InquiryMapper implements BaseMapper<Inquiry, InquiryDto> {
    public InquiryDto toDto(Inquiry row) {
        return new InquiryDto(row.id, row.createdAt, row.contact, row.company, row.email, row.phone, row.interests, row.budget, row.notes, row.status, row.customerId, row.officeMailStatus, row.confirmationMailStatus);
    }

    public Inquiry toEntity(InquiryDto dto) {
        var row = new Inquiry();
        row.contact = dto.contact();
        row.company = dto.company();
        row.email = dto.email();
        row.phone = dto.phone();
        row.interests = dto.interests();
        row.budget = dto.budget();
        row.notes = dto.notes();
        row.status = dto.status();
        row.customerId = dto.customerId();
        return row;
    }
}
