package at.etwodigital.core.mapper;

import at.etwodigital.core.entity.Expense;
import at.etwodigital.core.dto.ExpenseDto;
import org.springframework.stereotype.Component;

@Component
public class ExpenseMapper implements BaseMapper<Expense, ExpenseDto> {
    public ExpenseDto toDto(Expense row) {
        return new ExpenseDto(row.id, row.createdAt, row.customerId, row.title, row.category, row.amount, row.cycle, row.startDate, row.endDate);
    }

    public Expense toEntity(ExpenseDto dto) {
        var row = new Expense();
        row.customerId = dto.customerId();
        row.title = dto.title();
        row.category = dto.category();
        row.amount = dto.amount();
        row.cycle = dto.cycle();
        row.startDate = dto.startDate();
        row.endDate = dto.endDate();
        return row;
    }
}
