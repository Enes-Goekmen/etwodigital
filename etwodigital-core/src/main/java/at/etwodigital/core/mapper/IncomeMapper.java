package at.etwodigital.core.mapper;

import at.etwodigital.core.entity.Income;
import at.etwodigital.core.dto.IncomeDto;
import org.springframework.stereotype.Component;

@Component
public class IncomeMapper implements BaseMapper<Income, IncomeDto> {
    public IncomeDto toDto(Income row) {
        return new IncomeDto(row.id, row.createdAt, row.customerId, row.title, row.amount, row.startDate);
    }

    public Income toEntity(IncomeDto dto) {
        var row = new Income();
        row.customerId = dto.customerId();
        row.title = dto.title();
        row.amount = dto.amount();
        row.startDate = dto.startDate();
        return row;
    }
}
