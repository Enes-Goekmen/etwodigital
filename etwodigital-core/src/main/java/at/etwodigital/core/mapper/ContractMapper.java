package at.etwodigital.core.mapper;

import at.etwodigital.core.entity.Contract;
import at.etwodigital.core.dto.ContractDto;
import org.springframework.stereotype.Component;

@Component
public class ContractMapper implements BaseMapper<Contract, ContractDto> {
    public ContractDto toDto(Contract row) {
        return new ContractDto(row.id, row.createdAt, row.customerId, row.title, row.category, row.amount, row.cycle, row.startDate, row.endDate, row.notice, row.renewal);
    }

    public Contract toEntity(ContractDto dto) {
        var row = new Contract();
        row.customerId = dto.customerId();
        row.title = dto.title();
        row.category = dto.category();
        row.amount = dto.amount();
        row.cycle = dto.cycle();
        row.startDate = dto.startDate();
        row.endDate = dto.endDate();
        row.notice = dto.notice();
        row.renewal = Boolean.TRUE.equals(dto.renewal());
        return row;
    }
}
