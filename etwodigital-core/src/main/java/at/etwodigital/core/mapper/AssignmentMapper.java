package at.etwodigital.core.mapper;

import at.etwodigital.core.entity.Assignment;
import at.etwodigital.core.dto.AssignmentDto;
import org.springframework.stereotype.Component;

@Component
public class AssignmentMapper implements BaseMapper<Assignment, AssignmentDto> {
    public AssignmentDto toDto(Assignment row) {
        return new AssignmentDto(row.id, row.createdAt, row.infrastructureId, row.customerId, row.startDate, row.endDate, row.percent);
    }

    public Assignment toEntity(AssignmentDto dto) {
        var row = new Assignment();
        row.infrastructureId = dto.infrastructureId();
        row.customerId = dto.customerId();
        row.startDate = dto.startDate();
        row.endDate = dto.endDate();
        row.percent = dto.percent();
        return row;
    }
}
