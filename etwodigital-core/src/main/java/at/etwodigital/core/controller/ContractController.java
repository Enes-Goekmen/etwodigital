package at.etwodigital.core.controller;

import at.etwodigital.core.dto.ContractDto;
import at.etwodigital.core.entity.Contract;
import at.etwodigital.core.mapper.ContractMapper;
import at.etwodigital.core.repository.ContractRepository;
import at.etwodigital.core.service.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contract")
public class ContractController extends BaseController<Contract, ContractDto> {
    public ContractController(ContractRepository repo, ContractMapper mapper, IntegrityService checks) {
        super(new BaseService<>(repo, mapper, checks));
    }
}
