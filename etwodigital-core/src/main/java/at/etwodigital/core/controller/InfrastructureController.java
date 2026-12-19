package at.etwodigital.core.controller;

import at.etwodigital.core.dto.InfrastructureDto;
import at.etwodigital.core.entity.Infrastructure;
import at.etwodigital.core.mapper.InfrastructureMapper;
import at.etwodigital.core.repository.InfrastructureRepository;
import at.etwodigital.core.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/infrastructure")
public class InfrastructureController extends BaseController<Infrastructure, InfrastructureDto> {
    public InfrastructureController(InfrastructureRepository repo, InfrastructureMapper mapper, IntegrityService checks) {
        super(new BaseService<>(repo, mapper, checks));
    }
}
