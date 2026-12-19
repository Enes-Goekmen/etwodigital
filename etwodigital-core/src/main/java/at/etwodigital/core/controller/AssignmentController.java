package at.etwodigital.core.controller;

import at.etwodigital.core.dto.AssignmentDto;
import at.etwodigital.core.entity.Assignment;
import at.etwodigital.core.mapper.AssignmentMapper;
import at.etwodigital.core.repository.AssignmentRepository;
import at.etwodigital.core.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignment")
public class AssignmentController extends BaseController<Assignment, AssignmentDto> {
    public AssignmentController(AssignmentRepository repo, AssignmentMapper mapper, IntegrityService checks) {
        super(new BaseService<>(repo, mapper, checks));
    }
}
