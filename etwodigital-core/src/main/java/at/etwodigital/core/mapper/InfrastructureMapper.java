package at.etwodigital.core.mapper;

import at.etwodigital.core.entity.Infrastructure;
import at.etwodigital.core.dto.InfrastructureDto;
import org.springframework.stereotype.Component;

@Component
public class InfrastructureMapper implements BaseMapper<Infrastructure, InfrastructureDto> {
    public InfrastructureDto toDto(Infrastructure row) {
        return new InfrastructureDto(row.id, row.createdAt, row.title, row.amount, row.cycle, row.startDate, row.endDate, row.mode);
    }

    public Infrastructure toEntity(InfrastructureDto dto) {
        var row = new Infrastructure();
        row.title = dto.title();
        row.amount = dto.amount();
        row.cycle = dto.cycle();
        row.startDate = dto.startDate();
        row.endDate = dto.endDate();
        row.mode = dto.mode();
        return row;
    }
}
